package com.dataprocessing.api.dto.file;

import lombok.Builder;

import java.time.LocalDateTime;

@Builder
public record FileDetailsResponse(
    Long id,
    String filename,
    String mimeType,
    String status,
    LocalDateTime uploadedAt,
    Long transactionCount,
    Long rejectedTransactionCount
) {
}
