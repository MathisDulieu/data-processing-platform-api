package com.dataprocessing.api.controller;

import com.dataprocessing.api.dto.rejected.RejectedTransactionResponse;
import com.dataprocessing.api.service.RejectedTransactionService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(RejectedTransactionController.class)
@ActiveProfiles("test")
class RejectedTransactionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private RejectedTransactionService rejectedTransactionService;

    @Test
    void shouldReturnAllRejectedTransactions() throws Exception {
        // Arrange
        RejectedTransactionResponse rejectedTransactionResponse1 = RejectedTransactionResponse.builder()
            .id(1L)
            .importLogId(10L)
            .reference("REF-1")
            .field("amount")
            .reason("Invalid amount format")
            .rejectedAt(LocalDateTime.of(2025, 1, 15, 10, 0))
            .build();

        RejectedTransactionResponse rejectedTransactionResponse2 = RejectedTransactionResponse.builder()
            .id(2L)
            .importLogId(11L)
            .reference("REF-2")
            .field("any")
            .reason("Any reason")
            .rejectedAt(LocalDateTime.of(2025, 1, 15, 10, 1))
            .build();

        when(rejectedTransactionService.findAll()).thenReturn(List.of(rejectedTransactionResponse1, rejectedTransactionResponse2));

        // Act & Assert
        String expectedJsonResponse = """
            [
              {
                "id": 1,
                "importLogId": 10,
                "reference": "REF-1",
                "field": "amount",
                "reason": "Invalid amount format",
                "rejectedAt": "2025-01-15T10:00:00"
              },
              {
                "id": 2,
                "importLogId": 11,
                "reference": "REF-2",
                "field": "any",
                "reason": "Any reason",
                "rejectedAt": "2025-01-15T10:01:00"
              }
            ]
            """;

        mockMvc.perform(get("/rejected-transactions"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON))
            .andExpect(content().json(expectedJsonResponse));
    }

    @Test
    void shouldReturnRejectedTransactionById() throws Exception {
        // Arrange
        RejectedTransactionResponse rejectedTransactionResponse = RejectedTransactionResponse.builder()
            .id(1L)
            .importLogId(10L)
            .reference("REF-1")
            .field("amount")
            .reason("Invalid amount format")
            .rejectedAt(LocalDateTime.of(2025, 1, 15, 10, 0))
            .build();

        when(rejectedTransactionService.findById(any())).thenReturn(rejectedTransactionResponse);

        // Act & Assert
        String expectedJsonResponse = """
            {
              "id": 1,
              "importLogId": 10,
              "reference": "REF-1",
              "field": "amount",
              "reason": "Invalid amount format",
              "rejectedAt": "2025-01-15T10:00:00"
            }
            """;

        mockMvc.perform(get("/rejected-transactions/1"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON))
            .andExpect(content().json(expectedJsonResponse));

        verify(rejectedTransactionService).findById(1L);
    }

}
