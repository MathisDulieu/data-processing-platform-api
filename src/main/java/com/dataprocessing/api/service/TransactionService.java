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

        return TransactionSummaryResponse.builder()
            .totalTransactions((long) transactions.size())
            .totalAmount(this.computeTotalAmount(transactions))
            .currencies(this.computeCurrencies(transactions))
            .categories(this.computeCategories(transactions))
            .build();
    }

    private BigDecimal computeTotalAmount(final List<Transaction> transactions) {
        return transactions.stream()
            .map(Transaction::amount)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private List<String> computeCurrencies(final List<Transaction> transactions) {
        return transactions.stream()
            .map(Transaction::currency)
            .distinct()
            .toList();
    }

    private List<CategorySummary> computeCategories(final List<Transaction> transactions) {
        return transactions.stream()
            .collect(Collectors.groupingBy(transaction -> transaction.category() != null ? transaction.category() : "UNCATEGORIZED"))
            .entrySet().stream()
            .map(this::toCategorySummary)
            .toList();
    }

    private CategorySummary toCategorySummary(final Map.Entry<String, List<Transaction>> entry) {
        return CategorySummary.builder()
            .category(entry.getKey())
            .count((long) entry.getValue().size())
            .totalAmount(this.computeTotalAmount(entry.getValue()))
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
