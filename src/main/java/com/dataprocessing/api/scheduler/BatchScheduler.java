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

    private void run() {
        Optional.of(batchSchedulerProperties)
            .filter(props -> Boolean.TRUE.equals(props.enabled()))
            .flatMap(props -> batchScheduleRepository.findCurrent())
            .filter(schedule -> Boolean.TRUE.equals(schedule.enabled()))
            .ifPresent(this::dispatch);
    }

    private void dispatch(final BatchSchedule schedule) {
        switch (schedule.scheduleType()) {
            case CRON -> runIfCronMatches(schedule.cronExpression());
            case FIXED_DELAY -> runIfDelayElapsed(schedule.fixedDelayMs());
            default -> log.warn("Unknown schedule type: {}", schedule.scheduleType());
        }
    }

    private void runIfCronMatches(final String cronExpression) {
        final LocalDateTime now = LocalDateTime.now().withNano(0);
        final CronExpression cron = CronExpression.parse(cronExpression);

        if (nextScheduledAt == null) {
            nextScheduledAt = cron.next(now.minusSeconds(1));
        }

        if (now.equals(nextScheduledAt)) {
            executeAndReschedule(cron, now);
        } else if (now.isAfter(nextScheduledAt)) {
            logLateExecution(now);
            executeAndReschedule(cron, now);
        }
    }

    private void executeAndReschedule(final CronExpression cron, final LocalDateTime now) {
        execute();
        nextScheduledAt = cron.next(now);
    }

    private void logLateExecution(final LocalDateTime now) {
        final long secondsLate = Duration.between(nextScheduledAt, now).toSeconds();
        log.warn("Late execution ({}s late) for scheduled at {}", secondsLate, nextScheduledAt);
    }

    private void runIfDelayElapsed(final long fixedDelayMs) {
        Optional.ofNullable(lastExecutionAt)
            .map(last -> Duration.between(last, LocalDateTime.now()).toMillis())
            .filter(elapsed -> elapsed >= fixedDelayMs)
            .ifPresentOrElse(
                elapsed -> execute(),
                () -> Optional.ofNullable(lastExecutionAt).ifPresentOrElse(
                    last -> log.debug("Batch scheduler delay not elapsed, skipping"),
                    this::execute
                )
            );
    }

    private void execute() {
        if (!running.compareAndSet(false, true)) {
            log.warn("Batch already running, skipping trigger at {}", LocalDateTime.now());
            return;
        }
        try {
            log.info("Batch scheduler triggered at {}", LocalDateTime.now());
            lastExecutionAt = LocalDateTime.now();
            batchClient.run();
            log.info("Batch scheduler completed at {}", LocalDateTime.now());
        } finally {
            running.set(false);
        }
    }
}
