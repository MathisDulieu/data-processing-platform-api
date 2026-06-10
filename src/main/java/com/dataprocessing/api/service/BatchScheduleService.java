package com.dataprocessing.api.service;

import com.dataprocessing.api.dto.scheduler.BatchScheduleRequest;
import com.dataprocessing.api.dto.scheduler.BatchScheduleResponse;
import com.dataprocessing.api.dto.scheduler.BatchScheduleStatusResponse;
import com.dataprocessing.api.exception.BatchScheduleException;
import com.dataprocessing.api.model.BatchSchedule;
import com.dataprocessing.api.repository.BatchScheduleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.support.CronExpression;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class BatchScheduleService {

    private static final String CRON = "CRON";
    private static final String FIXED_DELAY = "FIXED_DELAY";

    private final BatchScheduleRepository batchScheduleRepository;

    public BatchScheduleStatusResponse findCurrent() {
        final BatchSchedule batchSchedule = this.getCurrentSchedule();

        return BatchScheduleStatusResponse.builder()
            .enabled(batchSchedule.enabled())
            .scheduleType(batchSchedule.scheduleType())
            .cronExpression(batchSchedule.cronExpression())
            .fixedDelayMs(batchSchedule.fixedDelayMs())
            .lastExecutionAt(batchSchedule.lastExecutionAt())
            .nextExecutionAt(batchSchedule.nextExecutionAt())
            .build();
    }

    public BatchScheduleResponse update(final BatchScheduleRequest request) {
        this.validate(request);

        final BatchSchedule currentBatchSchedule = this.getCurrentSchedule();
        batchScheduleRepository.update(BatchSchedule.builder()
            .id(currentBatchSchedule.id())
            .enabled(request.enabled())
            .scheduleType(request.scheduleType())
            .cronExpression(request.cronExpression())
            .fixedDelayMs(request.fixedDelayMs())
            .build());

        return this.toResponse(this.getCurrentSchedule());
    }

    public BatchScheduleResponse disable() {
        final BatchSchedule currentBatchSchedule = this.getCurrentSchedule();
        batchScheduleRepository.update(BatchSchedule.builder()
            .id(currentBatchSchedule.id())
            .enabled(false)
            .scheduleType(currentBatchSchedule.scheduleType())
            .cronExpression(currentBatchSchedule.cronExpression())
            .fixedDelayMs(currentBatchSchedule.fixedDelayMs())
            .build());

        return this.toResponse(this.getCurrentSchedule());
    }

    private BatchSchedule getCurrentSchedule() {
        return batchScheduleRepository.findCurrent()
            .orElseThrow(() -> new BatchScheduleException("No batch schedule configuration found"));
    }

    private void validate(final BatchScheduleRequest request) {
        if (!Boolean.TRUE.equals(request.enabled())) {
            return;
        }

        if (request.scheduleType() == null || request.scheduleType().isBlank()) {
            throw new BatchScheduleException("scheduleType must be given when schedule is enabled");
        }

        if (CRON.equals(request.scheduleType())) {
            this.validateCron(request.cronExpression());
            return;
        }

        if (FIXED_DELAY.equals(request.scheduleType())) {
            this.validateFixedDelay(request.fixedDelayMs());
            return;
        }

        throw new BatchScheduleException("Unsupported schedule type: " + request.scheduleType());
    }

    private void validateCron(final String cronExpression) {
        if (cronExpression == null || cronExpression.isBlank()) {
            throw new BatchScheduleException("cronExpression must be given for CRON schedule");
        }

        if (!CronExpression.isValidExpression(cronExpression)) {
            throw new BatchScheduleException("Invalid cron expression: " + cronExpression);
        }
    }

    private void validateFixedDelay(final Long fixedDelayMs) {
        if (fixedDelayMs == null || fixedDelayMs <= 0) {
            throw new BatchScheduleException("fixedDelayMs must be greater than 0 for FIXED_DELAY schedule");
        }
    }

    private BatchScheduleResponse toResponse(final BatchSchedule schedule) {
        return BatchScheduleResponse.builder()
            .id(schedule.id())
            .enabled(schedule.enabled())
            .scheduleType(schedule.scheduleType())
            .cronExpression(schedule.cronExpression())
            .fixedDelayMs(schedule.fixedDelayMs())
            .updatedAt(schedule.updatedAt())
            .build();
    }
}
