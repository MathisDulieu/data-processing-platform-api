package com.dataprocessing.api.dto.rejected;

import lombok.Builder;

import java.time.LocalDateTime;

@Builder
public record RejectedTransactionResponse(
    Long id,
    Long importLogId,
    String reference,
    String field,
    String reason,
    LocalDateTime rejectedAt
) {
}
