package com.dataprocessing.api.dto.batch;

import java.time.LocalDateTime;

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
