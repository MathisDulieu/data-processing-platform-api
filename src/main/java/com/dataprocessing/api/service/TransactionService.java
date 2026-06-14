package com.dataprocessing.api.service;

import com.dataprocessing.api.dto.transaction.CategorySummary;
import com.dataprocessing.api.dto.transaction.TransactionResponse;
import com.dataprocessing.api.dto.transaction.TransactionSummaryResponse;
import com.dataprocessing.api.exception.TransactionNotFoundException;
import com.dataprocessing.api.model.Transaction;
import com.dataprocessing.api.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TransactionService {

    private final TransactionRepository transactionRepository;

    public List<TransactionResponse> findAll() {
        return transactionRepository.findAll()
            .stream()
            .map(this::toResponse)
            .toList();
    }

    public TransactionResponse findById(final Long id) {
        final Transaction transaction = transactionRepository.findById(id)
            .orElseThrow(() -> new TransactionNotFoundException(id));

        return this.toResponse(transaction);
    }

    public TransactionSummaryResponse summary() {
        final List<Transaction> transactions = transactionRepository.findAll();

        final BigDecimal totalAmount = transactions.stream()
            .map(Transaction::amount)
            .reduce(BigDecimal.ZERO, BigDecimal::add);

        final List<String> currencies = transactions.stream()
            .map(Transaction::currency)
            .distinct()
            .toList();

        final Map<String, List<Transaction>> byCategory = transactions.stream()
            .collect(Collectors.groupingBy(transaction -> transaction.category() != null ? transaction.category() : "UNCATEGORIZED"));

        final List<CategorySummary> categories = byCategory.entrySet().stream()
            .map(entry -> CategorySummary.builder()
                .category(entry.getKey())
                .count((long) entry.getValue().size())
                .totalAmount(
                    entry.getValue().stream()
                        .map(Transaction::amount)
                        .reduce(BigDecimal.ZERO, BigDecimal::add)
                ).build()
            ).toList();

        return TransactionSummaryResponse.builder()
            .totalTransactions((long) transactions.size())
            .totalAmount(totalAmount)
            .currencies(currencies)
            .categories(categories)
            .build();
    }

    private TransactionResponse toResponse(final Transaction transaction) {
        return TransactionResponse.builder()
            .id(transaction.id())
            .reference(transaction.reference())
            .label(transaction.label())
            .amount(transaction.amount())
            .currency(transaction.currency())
            .date(transaction.date())
            .category(transaction.category())
            .uploadedFileId(transaction.uploadedFileId())
            .build();
    }
}
