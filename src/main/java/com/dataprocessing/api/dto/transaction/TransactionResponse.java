package com.dataprocessing.api.dto.transaction;

import lombok.Builder;

import java.math.BigDecimal;
import java.time.LocalDate;

@Builder
public record TransactionResponse(
    Long id,
    String reference,
    String label,
    BigDecimal amount,
    String currency,
    LocalDate date,
    String category,
    Long uploadedFileId
) {
}
