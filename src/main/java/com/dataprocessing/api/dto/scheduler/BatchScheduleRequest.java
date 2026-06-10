package com.dataprocessing.api.dto.scheduler;

import jakarta.validation.constraints.NotNull;

public record BatchScheduleRequest(
    @NotNull
    Boolean enabled,
    String scheduleType,
    String cronExpression,
    Long fixedDelayMs
) {
}
