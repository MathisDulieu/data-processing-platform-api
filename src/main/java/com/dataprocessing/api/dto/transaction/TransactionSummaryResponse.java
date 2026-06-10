package com.dataprocessing.api.dto.transaction;

import lombok.Builder;

import java.math.BigDecimal;
import java.util.List;

@Builder
public record TransactionSummaryResponse(
    Long totalTransactions,
    BigDecimal totalAmount,
    List<String> currencies,
    List<CategorySummary> categories
) {
}
