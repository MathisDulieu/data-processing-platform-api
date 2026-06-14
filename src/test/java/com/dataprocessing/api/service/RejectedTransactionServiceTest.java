package com.dataprocessing.api.service;

import com.dataprocessing.api.dto.rejected.RejectedTransactionResponse;
import com.dataprocessing.api.exception.RejectedTransactionNotFoundException;
import com.dataprocessing.api.model.RejectedTransaction;
import com.dataprocessing.api.repository.RejectedTransactionRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RejectedTransactionServiceTest {

    @Mock
    private RejectedTransactionRepository rejectedTransactionRepository;

    @InjectMocks
    private RejectedTransactionService rejectedTransactionService;

    @Test
    void shouldReturnAllRejectedTransactions() {
        // Arrange
        RejectedTransaction rejectedTransaction1 = RejectedTransaction.builder()
            .id(1L)
            .importLogId(10L)
            .reference("REF-001")
            .field("amount")
            .reason("Amount is required")
            .rejectedAt(LocalDateTime.of(2025, 1, 15, 10, 0))
            .build();

        RejectedTransaction rejectedTransaction2 = RejectedTransaction.builder()
            .id(2L)
            .importLogId(10L)
            .reference("REF-002")
            .field("date")
            .reason("Date format is invalid")
            .rejectedAt(LocalDateTime.of(2025, 1, 15, 10, 1))
            .build();

        when(rejectedTransactionRepository.findAll()).thenReturn(List.of(rejectedTransaction1, rejectedTransaction2));

        // Act
        List<RejectedTransactionResponse> rejectedTransactionResponses = rejectedTransactionService.findAll();

        // Assert
        RejectedTransactionResponse expectedRejectedTransactionResponse1 = RejectedTransactionResponse.builder()
            .id(1L)
            .importLogId(10L)
            .reference("REF-001")
            .field("amount")
            .reason("Amount is required")
            .rejectedAt(LocalDateTime.of(2025, 1, 15, 10, 0))
            .build();

        RejectedTransactionResponse expectedRejectedTransactionResponse2 = RejectedTransactionResponse.builder()
            .id(2L)
            .importLogId(10L)
            .reference("REF-002")
            .field("date")
            .reason("Date format is invalid")
            .rejectedAt(LocalDateTime.of(2025, 1, 15, 10, 1))
            .build();

        assertThat(rejectedTransactionResponses).containsExactly(expectedRejectedTransactionResponse1, expectedRejectedTransactionResponse2);
    }

    @Test
    void shouldReturnRejectedTransaction() {
        // Arrange
        RejectedTransaction rejectedTransaction = RejectedTransaction.builder()
            .id(1L)
            .importLogId(10L)
            .reference("REF-001")
            .field("amount")
            .reason("Amount is required")
            .rejectedAt(LocalDateTime.of(2025, 1, 15, 10, 0))
            .build();

        when(rejectedTransactionRepository.findById(any())).thenReturn(Optional.of(rejectedTransaction));

        // Act
        RejectedTransactionResponse rejectedTransactionResponse = rejectedTransactionService.findById(1L);

        // Assert
        RejectedTransactionResponse expectedRejectedTransactionResponse = RejectedTransactionResponse.builder()
            .id(1L)
            .importLogId(10L)
            .reference("REF-001")
            .field("amount")
            .reason("Amount is required")
            .rejectedAt(LocalDateTime.of(2025, 1, 15, 10, 0))
            .build();

        assertThat(rejectedTransactionResponse).isEqualTo(expectedRejectedTransactionResponse);

        verify(rejectedTransactionRepository).findById(1L);
    }

    @Test
    void shouldThrowRejectedTransactionNotFoundException_whenIdDoesNotExist() {
        // Arrange
        when(rejectedTransactionRepository.findById(any())).thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> rejectedTransactionService.findById(99L))
            .isInstanceOf(RejectedTransactionNotFoundException.class)
            .hasMessage("Rejected transaction not found with id: 99");
    }
}
