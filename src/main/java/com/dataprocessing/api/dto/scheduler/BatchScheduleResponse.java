package com.dataprocessing.api.dto.scheduler;

import lombok.Builder;

import java.time.LocalDateTime;

@Builder
public record BatchScheduleResponse(
    Long id,
    Boolean enabled,
    String scheduleType,
    String cronExpression,
    Long fixedDelayMs,
    LocalDateTime updatedAt
) {
}
