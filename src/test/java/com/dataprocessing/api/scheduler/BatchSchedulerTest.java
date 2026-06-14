package com.dataprocessing.api.scheduler;

import com.dataprocessing.api.client.BatchClient;
import com.dataprocessing.api.model.BatchSchedule;
import com.dataprocessing.api.repository.BatchScheduleRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.scheduling.config.ScheduledTaskRegistrar;
import org.springframework.scheduling.support.CronExpression;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BatchSchedulerTest {

    @Mock
    private BatchClient batchClient;

    @Mock
    private BatchScheduleRepository batchScheduleRepository;

    @Mock
    private ScheduledTaskRegistrar taskRegistrar;

    @Test
    void shouldRegisterTriggerTask() {
        // Arrange
        BatchScheduler scheduler = new BatchScheduler(batchClient, batchScheduleRepository, new BatchSchedulerProperties(true));

        // Act
        scheduler.configureTasks(taskRegistrar);

        // Assert
        verify(taskRegistrar).addTriggerTask(any(Runnable.class), any());
    }

    @Test
    void shouldNotRunBatch_whenSchedulerDisabled() {
        // Arrange
        BatchScheduler scheduler = new BatchScheduler(batchClient, batchScheduleRepository, new BatchSchedulerProperties(false));

        // Act
        triggerTask(scheduler).run();

        // Assert
        verify(batchScheduleRepository, never()).findCurrent();
        verify(batchClient, never()).run();
    }

    @Test
    void shouldNotRunBatch_whenNoScheduleExists() {
        // Arrange
        BatchScheduler scheduler = new BatchScheduler(batchClient, batchScheduleRepository, new BatchSchedulerProperties(true));

        when(batchScheduleRepository.findCurrent()).thenReturn(Optional.empty());

        // Act
        triggerTask(scheduler).run();

        // Assert
        verify(batchClient, never()).run();
    }

    @Test
    void shouldNotRunBatch_whenScheduleDisabled() {
        // Arrange
        BatchScheduler scheduler = new BatchScheduler(batchClient, batchScheduleRepository, new BatchSchedulerProperties(true));

        BatchSchedule schedule = BatchSchedule.builder()
            .id(1L)
            .enabled(false)
            .scheduleType("CRON")
            .cronExpression("* * * * * *")
            .build();

        when(batchScheduleRepository.findCurrent()).thenReturn(Optional.of(schedule));

        // Act
        triggerTask(scheduler).run();

        // Assert
        verify(batchClient, never()).run();
    }

    @Test
    void shouldRunBatch_whenCronScheduleDue() {
        // Arrange
        BatchScheduler scheduler = new BatchScheduler(batchClient, batchScheduleRepository, new BatchSchedulerProperties(true));

        BatchSchedule schedule = BatchSchedule.builder()
            .id(1L)
            .enabled(true)
            .scheduleType("CRON")
            .cronExpression("* * * * * *")
            .build();

        when(batchScheduleRepository.findCurrent()).thenReturn(Optional.of(schedule));

        // Act
        triggerTask(scheduler).run();

        // Assert
        verify(batchClient).run();
        verify(batchScheduleRepository).updateExecutionTimes(eq(1L), any(LocalDateTime.class), any(LocalDateTime.class));
    }

    @Test
    void shouldRunBatch_onFirstExecution_forFixedDelaySchedule() {
        // Arrange
        BatchScheduler scheduler = new BatchScheduler(batchClient, batchScheduleRepository, new BatchSchedulerProperties(true));

        BatchSchedule schedule = BatchSchedule.builder()
            .id(2L)
            .enabled(true)
            .scheduleType("FIXED_DELAY")
            .fixedDelayMs(60_000L)
            .build();

        when(batchScheduleRepository.findCurrent()).thenReturn(Optional.of(schedule));

        // Act
        triggerTask(scheduler).run();

        // Assert
        verify(batchClient).run();
        verify(batchScheduleRepository).updateExecutionTimes(eq(2L), any(LocalDateTime.class), any(LocalDateTime.class));
    }

    @Test
    void shouldRunBatch_whenFixedDelayElapsed() {
        // Arrange
        BatchScheduler scheduler = new BatchScheduler(batchClient, batchScheduleRepository, new BatchSchedulerProperties(true));

        BatchSchedule schedule = BatchSchedule.builder()
            .id(3L)
            .enabled(true)
            .scheduleType("FIXED_DELAY")
            .fixedDelayMs(0L)
            .build();

        when(batchScheduleRepository.findCurrent()).thenReturn(Optional.of(schedule));

        Runnable task = triggerTask(scheduler);

        // Act
        task.run();
        task.run();

        // Assert
        verify(batchClient, times(2)).run();
    }

    @Test
    void shouldNotRunBatch_whenFixedDelayNotElapsed() {
        // Arrange
        BatchScheduler scheduler = new BatchScheduler(batchClient, batchScheduleRepository, new BatchSchedulerProperties(true));

        BatchSchedule schedule = BatchSchedule.builder()
            .id(4L)
            .enabled(true)
            .scheduleType("FIXED_DELAY")
            .fixedDelayMs(60_000L)
            .build();

        when(batchScheduleRepository.findCurrent()).thenReturn(Optional.of(schedule));

        Runnable task = triggerTask(scheduler);

        // Act
        task.run();
        task.run();

        // Assert
        verify(batchClient, times(1)).run();
        verify(batchScheduleRepository, times(1)).updateExecutionTimes(eq(4L), any(), any());
    }

    @Test
    void shouldUpdateExecutionTimes_forCronSchedule() {
        // Arrange
        BatchScheduler scheduler = new BatchScheduler(batchClient, batchScheduleRepository, new BatchSchedulerProperties(true));

        BatchSchedule schedule = BatchSchedule.builder()
            .id(5L)
            .enabled(true)
            .scheduleType("CRON")
            .cronExpression("0 0 * * * *")
            .build();

        LocalDateTime executedAt = LocalDateTime.of(2024, 1, 1, 10, 30, 0);
        LocalDateTime expectedNext = CronExpression.parse("0 0 * * * *").next(executedAt);

        // Act
        scheduler.recordExecution(schedule, executedAt);

        // Assert
        verify(batchScheduleRepository).updateExecutionTimes(5L, executedAt, expectedNext);
    }

    @Test
    void shouldUpdateExecutionTimes_forFixedDelaySchedule() {
        // Arrange
        BatchScheduler scheduler = new BatchScheduler(batchClient, batchScheduleRepository, new BatchSchedulerProperties(true));

        BatchSchedule schedule = BatchSchedule.builder()
            .id(6L)
            .enabled(true)
            .scheduleType("FIXED_DELAY")
            .fixedDelayMs(30_000L)
            .build();

        LocalDateTime executedAt = LocalDateTime.of(2024, 1, 1, 10, 30, 0);

        // Act
        scheduler.recordExecution(schedule, executedAt);

        // Assert
        verify(batchScheduleRepository).updateExecutionTimes(6L, executedAt, executedAt.plus(Duration.ofMillis(30_000L)));
    }

    @Test
    void shouldNotRunBatch_whenScheduleTypeIsUnknown() {
        // Arrange
        BatchScheduler scheduler = new BatchScheduler(batchClient, batchScheduleRepository, new BatchSchedulerProperties(true));

        BatchSchedule schedule = BatchSchedule.builder()
            .id(1L)
            .enabled(true)
            .scheduleType("UNKNOWN")
            .build();

        when(batchScheduleRepository.findCurrent()).thenReturn(Optional.of(schedule));

        // Act
        triggerTask(scheduler).run();

        // Assert
        verify(batchClient, never()).run();
        verify(batchScheduleRepository, never()).updateExecutionTimes(any(), any(), any());
    }

    private Runnable triggerTask(BatchScheduler scheduler) {
        scheduler.configureTasks(taskRegistrar);
        ArgumentCaptor<Runnable> captor = ArgumentCaptor.forClass(Runnable.class);
        verify(taskRegistrar).addTriggerTask(captor.capture(), any());
        return captor.getValue();
    }
}
