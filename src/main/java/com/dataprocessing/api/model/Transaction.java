package com.dataprocessing.api.model;

import lombok.Builder;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Builder
public record Transaction(
    Long id,
    String reference,
    String label,
    BigDecimal amount,
    String currency,
    LocalDate date,
    String category,
    Long uploadedFileId,
    LocalDateTime createdAt
) {
}
