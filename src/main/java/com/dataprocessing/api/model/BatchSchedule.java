package com.dataprocessing.api.model;

import lombok.Builder;

import java.time.LocalDateTime;

@Builder
public record BatchSchedule(
    Long id,
    Boolean enabled,
    String scheduleType,
    String cronExpression,
    Long fixedDelayMs,
    LocalDateTime lastExecutionAt,
    LocalDateTime nextExecutionAt,
    LocalDateTime createdAt,
    LocalDateTime updatedAt
) {
}
