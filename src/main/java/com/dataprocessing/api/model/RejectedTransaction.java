package com.dataprocessing.api.model;

import lombok.Builder;

import java.time.LocalDateTime;

@Builder
public record RejectedTransaction(
    Long id,
    Long importLogId,
    String reference,
    String field,
    String reason,
    LocalDateTime rejectedAt
) {
}
