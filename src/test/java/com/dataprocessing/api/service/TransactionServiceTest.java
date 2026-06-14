package com.dataprocessing.api.service;

import com.dataprocessing.api.dto.transaction.CategorySummary;
import com.dataprocessing.api.dto.transaction.TransactionResponse;
import com.dataprocessing.api.dto.transaction.TransactionSummaryResponse;
import com.dataprocessing.api.exception.TransactionNotFoundException;
import com.dataprocessing.api.model.Transaction;
import com.dataprocessing.api.repository.TransactionRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static java.util.Collections.emptyList;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TransactionServiceTest {

    @Mock
    private TransactionRepository transactionRepository;

    @InjectMocks
    private TransactionService transactionService;

    @Test
    void shouldReturnAllTransactions() {
        // Arrange
        Transaction transaction1 = Transaction.builder()
            .id(1L)
            .reference("REF-001")
            .label("Grocery shopping")
            .amount(new BigDecimal("42.50"))
            .currency("EUR")
            .date(LocalDate.of(2025, 1, 15))
            .category("Food")
            .uploadedFileId(10L)
            .build();

        Transaction transaction2 = Transaction.builder()
            .id(2L)
            .reference("REF-002")
            .label("Salary")
            .amount(new BigDecimal("2000.00"))
            .currency("EUR")
            .date(LocalDate.of(2025, 1, 20))
            .category("Income")
            .uploadedFileId(10L)
            .build();

        when(transactionRepository.findAll()).thenReturn(List.of(transaction1, transaction2));

        // Act
        List<TransactionResponse> transactionResponses = transactionService.findAll();

        // Assert
        TransactionResponse expectedTransactionResponse1 = TransactionResponse.builder()
            .id(1L)
            .reference("REF-001")
            .label("Grocery shopping")
            .amount(new BigDecimal("42.50"))
            .currency("EUR")
            .date(LocalDate.of(2025, 1, 15))
            .category("Food")
            .uploadedFileId(10L)
            .build();

        TransactionResponse expectedTransactionResponse2 = TransactionResponse.builder()
            .id(2L)
            .reference("REF-002")
            .label("Salary")
            .amount(new BigDecimal("2000.00"))
            .currency("EUR")
            .date(LocalDate.of(2025, 1, 20))
            .category("Income")
            .uploadedFileId(10L)
            .build();

        assertThat(transactionResponses).containsExactly(expectedTransactionResponse1, expectedTransactionResponse2);
    }

    @Test
    void shouldReturnTransaction() {
        // Arrange
        Transaction transaction = Transaction.builder()
            .id(1L)
            .reference("REF-001")
            .label("Grocery shopping")
            .amount(new BigDecimal("42.50"))
            .currency("EUR")
            .date(LocalDate.of(2025, 1, 15))
            .category("Food")
            .uploadedFileId(10L)
            .build();

        when(transactionRepository.findById(any())).thenReturn(Optional.of(transaction));

        // Act
        TransactionResponse transactionResponse = transactionService.findById(1L);

        // Assert
        TransactionResponse expectedTransactionResponse = TransactionResponse.builder()
            .id(1L)
            .reference("REF-001")
            .label("Grocery shopping")
            .amount(new BigDecimal("42.50"))
            .currency("EUR")
            .date(LocalDate.of(2025, 1, 15))
            .category("Food")
            .uploadedFileId(10L)
            .build();

        assertThat(transactionResponse).isEqualTo(expectedTransactionResponse);

        verify(transactionRepository).findById(1L);
    }

    @Test
    void shouldThrowTransactionNotFoundException_whenIdDoesNotExist() {
        // Arrange
        when(transactionRepository.findById(any())).thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> transactionService.findById(99L))
            .isInstanceOf(TransactionNotFoundException.class)
            .hasMessage("Transaction not found with id: 99");
    }

    @Test
    void shouldReturnTransactionSummary() {
        // Arrange
        Transaction transaction1 = Transaction.builder()
            .id(1L)
            .reference("REF-001")
            .label("Grocery shopping")
            .amount(new BigDecimal("42.50"))
            .currency("EUR")
            .date(LocalDate.of(2025, 1, 15))
            .category("Food")
            .uploadedFileId(10L)
            .build();

        Transaction transaction2 = Transaction.builder()
            .id(2L)
            .reference("REF-002")
            .label("Salary")
            .amount(new BigDecimal("2000.00"))
            .currency("EUR")
            .date(LocalDate.of(2025, 1, 20))
            .category("Income")
            .uploadedFileId(10L)
            .build();

        Transaction transaction3 = Transaction.builder()
            .id(3L)
            .reference("REF-003")
            .label("Restaurant")
            .amount(new BigDecimal("25.00"))
            .currency("USD")
            .date(LocalDate.of(2025, 1, 21))
            .category("Food")
            .uploadedFileId(10L)
            .build();

        Transaction transaction4 = Transaction.builder()
            .id(4L)
            .reference("REF-004")
            .label("Unknown")
            .amount(new BigDecimal("10.00"))
            .currency("EUR")
            .date(LocalDate.of(2025, 1, 15))
            .category(null)
            .uploadedFileId(10L)
            .build();

        when(transactionRepository.findAll()).thenReturn(List.of(transaction1, transaction2, transaction3, transaction4));

        // Act
        TransactionSummaryResponse transactionSummaryResponse = transactionService.summary();

        // Assert
        CategorySummary expectedCategorySummary1 = CategorySummary.builder()
            .category("Food")
            .count(2L)
            .totalAmount(new BigDecimal("67.50"))
            .build();

        CategorySummary expectedCategorySummary2 = CategorySummary.builder()
            .category("Income")
            .count(1L)
            .totalAmount(new BigDecimal("2000.00"))
            .build();

        CategorySummary expectedCategorySummary3 = CategorySummary.builder()
            .category("UNCATEGORIZED")
            .count(1L)
            .totalAmount(new BigDecimal("10.00"))
            .build();

        assertThat(transactionSummaryResponse.totalTransactions()).isEqualTo(4L);
        assertThat(transactionSummaryResponse.totalAmount()).isEqualTo(new BigDecimal("2077.50"));
        assertThat(transactionSummaryResponse.currencies()).containsExactlyInAnyOrder("EUR", "USD");
        assertThat(transactionSummaryResponse.categories()).containsExactlyInAnyOrder(expectedCategorySummary1, expectedCategorySummary2, expectedCategorySummary3);
    }

    @Test
    void shouldReturnEmptySummary_whenNoTransactionsExist() {
        // Arrange
        when(transactionRepository.findAll()).thenReturn(emptyList());

        // Act
        TransactionSummaryResponse transactionSummaryResponse = transactionService.summary();

        // Assert
        TransactionSummaryResponse expectedTransactionSummaryResponse = TransactionSummaryResponse.builder()
            .totalTransactions(0L)
            .totalAmount(BigDecimal.ZERO)
            .currencies(List.of())
            .categories(List.of())
            .build();

        assertThat(transactionSummaryResponse).isEqualTo(expectedTransactionSummaryResponse);
    }
}
