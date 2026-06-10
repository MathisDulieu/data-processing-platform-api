package com.dataprocessing.api.dto.scheduler;

import lombok.Builder;

import java.time.LocalDateTime;

@Builder
public record BatchScheduleStatusResponse(
    Boolean enabled,
    String scheduleType,
    String cronExpression,
    Long fixedDelayMs,
    LocalDateTime lastExecutionAt,
    LocalDateTime nextExecutionAt
) {
}
