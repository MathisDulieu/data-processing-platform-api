package com.dataprocessing.api.dto.batch;

import lombok.Builder;

import java.time.LocalDateTime;

@Builder
public record BatchStatusResponse(
    String status,
    Integer totalRecords,
    Integer validRecords,
    Integer rejectedRecords,
    LocalDateTime startedAt,
    LocalDateTime finishedAt,
    String message
) {
}
