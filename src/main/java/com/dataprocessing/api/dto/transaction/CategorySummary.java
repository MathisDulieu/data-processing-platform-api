package com.dataprocessing.api.dto.transaction;

import lombok.Builder;

import java.math.BigDecimal;

@Builder
public record CategorySummary(
    String category,
    Long count,
    BigDecimal totalAmount
) {
}
