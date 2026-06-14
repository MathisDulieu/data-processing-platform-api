package com.dataprocessing.api.controller;

import com.dataprocessing.api.dto.transaction.CategorySummary;
import com.dataprocessing.api.dto.transaction.TransactionResponse;
import com.dataprocessing.api.dto.transaction.TransactionSummaryResponse;
import com.dataprocessing.api.service.TransactionService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(TransactionController.class)
@ActiveProfiles("test")
class TransactionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private TransactionService transactionService;

    @Test
    void shouldReturnAllTransactions() throws Exception {
        // Arrange
        TransactionResponse transactionResponse1 = TransactionResponse.builder()
            .id(1L)
            .reference("REF-1")
            .label("Groceries")
            .amount(new BigDecimal("42.50"))
            .currency("EUR")
            .date(LocalDate.of(2025, 1, 15))
            .category("FOOD")
            .uploadedFileId(10L)
            .build();

        TransactionResponse transactionResponse2 = TransactionResponse.builder()
            .id(2L)
            .reference("REF-2")
            .label("Any Label")
            .amount(new BigDecimal("30.02"))
            .currency("EUR")
            .date(LocalDate.of(2025, 1, 16))
            .category("ANY")
            .uploadedFileId(11L)
            .build();

        when(transactionService.findAll()).thenReturn(List.of(transactionResponse1, transactionResponse2));

        // Act & Assert
        String expectedJsonResponse = """
            [
              {
                "id": 1,
                "reference": "REF-1",
                "label": "Groceries",
                "amount": 42.50,
                "currency": "EUR",
                "date": "2025-01-15",
                "category": "FOOD",
                "uploadedFileId": 10
              },
              {
                "id": 2,
                "reference": "REF-2",
                "label": "Any Label",
                "amount": 30.02,
                "currency": "EUR",
                "date": "2025-01-16",
                "category": "ANY",
                "uploadedFileId": 11
              }
            ]
            """;

        mockMvc.perform(get("/transactions"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON))
            .andExpect(content().json(expectedJsonResponse));
    }

    @Test
    void shouldReturnTransactionById() throws Exception {
        // Arrange
        TransactionResponse transactionResponse = TransactionResponse.builder()
            .id(1L)
            .reference("REF-1")
            .label("Groceries")
            .amount(new BigDecimal("42.50"))
            .currency("EUR")
            .date(LocalDate.of(2025, 1, 15))
            .category("FOOD")
            .uploadedFileId(10L)
            .build();

        when(transactionService.findById(any())).thenReturn(transactionResponse);

        // Act & Assert
        String expectedJsonResponse = """
            {
              "id": 1,
              "reference": "REF-1",
              "label": "Groceries",
              "amount": 42.50,
              "currency": "EUR",
              "date": "2025-01-15",
              "category": "FOOD",
              "uploadedFileId": 10
            }
            """;

        mockMvc.perform(get("/transactions/1"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON))
            .andExpect(content().json(expectedJsonResponse));

        verify(transactionService).findById(1L);
    }

    @Test
    void shouldReturnTransactionSummary() throws Exception {
        // Arrange
        CategorySummary categorySummary1 = CategorySummary.builder()
            .category("FOOD")
            .count(2L)
            .totalAmount(new BigDecimal("142.50"))
            .build();

        CategorySummary categorySummary2 = CategorySummary.builder()
            .category("ANY")
            .count(3L)
            .totalAmount(new BigDecimal("208.05"))
            .build();

        TransactionSummaryResponse transactionSummaryResponse = TransactionSummaryResponse.builder()
            .totalTransactions(2L)
            .totalAmount(new BigDecimal("350.55"))
            .currencies(List.of("EUR", "ANY"))
            .categories(List.of(categorySummary1, categorySummary2))
            .build();

        when(transactionService.summary()).thenReturn(transactionSummaryResponse);

        // Act & Assert
        String expectedJsonResponse = """
            {
              "totalTransactions": 2,
              "totalAmount": 350.55,
              "currencies": ["EUR", "ANY"],
              "categories": [
                {
                  "category": "FOOD",
                  "count": 2,
                  "totalAmount": 142.50
                },
                {
                  "category": "ANY",
                  "count": 3,
                  "totalAmount": 208.05
                }
              ]
            }
            """;

        mockMvc.perform(get("/transactions/summary"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON))
            .andExpect(content().json(expectedJsonResponse));
    }
}
