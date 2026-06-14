package com.dataprocessing.api.scheduler;

import com.dataprocessing.api.client.BatchClient;
import com.dataprocessing.api.model.BatchSchedule;
import com.dataprocessing.api.repository.BatchScheduleRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.SchedulingConfigurer;
import org.springframework.scheduling.config.ScheduledTaskRegistrar;
import org.springframework.scheduling.support.CronExpression;
import org.springframework.scheduling.support.PeriodicTrigger;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Function;

@Slf4j
@Component
@RequiredArgsConstructor
public class BatchScheduler implements SchedulingConfigurer {

    private static final String CRON = "CRON";
    private static final String FIXED_DELAY = "FIXED_DELAY";
    private static final long POLL_INTERVAL_MS = 1_000L;

    private final BatchClient batchClient;
    private final BatchScheduleRepository batchScheduleRepository;
    private final BatchSchedulerProperties batchSchedulerProperties;

    private final AtomicBoolean running = new AtomicBoolean(false);

    private LocalDateTime lastExecutionAt;
    private LocalDateTime nextScheduledAt;

    @Override
    public void configureTasks(final ScheduledTaskRegistrar taskRegistrar) {
        taskRegistrar.addTriggerTask(
            this::run,
            triggerContext -> new PeriodicTrigger(Duration.ofMillis(POLL_INTERVAL_MS)).nextExecution(triggerContext)
        );
    }

    public void recordExecution(final BatchSchedule schedule, final LocalDateTime executedAt) {
        lastExecutionAt = executedAt;
        nextScheduledAt = computeNextExecution(schedule, executedAt);
        batchScheduleRepository.updateExecutionTimes(schedule.id(), lastExecutionAt, nextScheduledAt);
    }

    private void run() {
        Optional.of(batchSchedulerProperties)
            .filter(props -> Boolean.TRUE.equals(props.enabled()))
            .flatMap(props -> batchScheduleRepository.findCurrent())
            .filter(schedule -> Boolean.TRUE.equals(schedule.enabled()))
            .ifPresent(this::dispatch);
    }

    private void dispatch(final BatchSchedule schedule) {
        switch (schedule.scheduleType()) {
            case CRON -> runIfCronMatches(schedule.id(), schedule.cronExpression());
            case FIXED_DELAY -> runIfDelayElapsed(schedule.id(), schedule.fixedDelayMs());
            default -> log.warn("Unknown schedule type: {}", schedule.scheduleType());
        }
    }

    private void runIfCronMatches(final Long scheduleId, final String cronExpression) {
        final LocalDateTime now = LocalDateTime.now().withNano(0);
        final CronExpression cron = CronExpression.parse(cronExpression);

        if (nextScheduledAt == null) {
            nextScheduledAt = cron.next(now.minusSeconds(1));
        }

        if (now.equals(nextScheduledAt)) {
            executeAndReschedule(scheduleId, cron, now);
        } else if (now.isAfter(nextScheduledAt)) {
            logLateExecution(now);
            executeAndReschedule(scheduleId, cron, now);
        }
    }

    private void executeAndReschedule(final Long scheduleId, final CronExpression cron, final LocalDateTime now) {
        execute(scheduleId, afterRun -> cron.next(now));
    }

    private void logLateExecution(final LocalDateTime now) {
        final long secondsLate = Duration.between(nextScheduledAt, now).toSeconds();
        log.warn("Late execution ({}s late) for scheduled at {}", secondsLate, nextScheduledAt);
    }

    private void runIfDelayElapsed(final Long scheduleId, final long fixedDelayMs) {
        Optional.ofNullable(lastExecutionAt)
            .map(last -> Duration.between(last, LocalDateTime.now()).toMillis())
            .filter(elapsed -> elapsed >= fixedDelayMs)
            .ifPresentOrElse(
                elapsed -> execute(scheduleId, afterRun -> afterRun.plus(Duration.ofMillis(fixedDelayMs))),
                () -> Optional.ofNullable(lastExecutionAt).ifPresentOrElse(
                    last -> log.debug("Batch scheduler delay not elapsed, skipping"),
                    () -> execute(scheduleId, afterRun -> afterRun.plus(Duration.ofMillis(fixedDelayMs)))
                )
            );
    }

    private LocalDateTime computeNextExecution(final BatchSchedule schedule, final LocalDateTime executedAt) {
        return switch (schedule.scheduleType()) {
            case CRON -> CronExpression.parse(schedule.cronExpression()).next(executedAt.withNano(0));
            case FIXED_DELAY -> executedAt.plus(Duration.ofMillis(schedule.fixedDelayMs()));
            default -> null;
        };
    }

    private void execute(final Long scheduleId, final Function<LocalDateTime, LocalDateTime> nextExecutionResolver) {
        if (!running.compareAndSet(false, true)) {
            log.warn("Batch already running, skipping trigger at {}", LocalDateTime.now());
            return;
        }
        try {
            log.info("Batch scheduler triggered at {}", LocalDateTime.now());
            batchClient.run();
            lastExecutionAt = LocalDateTime.now();
            nextScheduledAt = nextExecutionResolver.apply(lastExecutionAt);
            batchScheduleRepository.updateExecutionTimes(scheduleId, lastExecutionAt, nextScheduledAt);
            log.info("Batch scheduler completed at {}", LocalDateTime.now());
        } finally {
            running.set(false);
        }
    }
}
