package com.dataprocessing.api.controller;

import com.dataprocessing.api.dto.batch.BatchRunResponse;
import com.dataprocessing.api.dto.batch.BatchStatusResponse;
import com.dataprocessing.api.service.BatchService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ActiveProfiles("test")
@WebMvcTest(BatchController.class)
class BatchControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private BatchService batchService;

    @Test
    void shouldReturnBatchRunResponse() throws Exception {
        // Arrange
        when(batchService.run()).thenReturn(new BatchRunResponse("completed", 3));

        // Act & Assert
        String expectedJsonResponse = """
            {
              "status": "completed",
              "processedFiles": 3
            }
            """;

        mockMvc.perform(post("/batch/run").contentType(MediaType.APPLICATION_JSON))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON))
            .andExpect(content().json(expectedJsonResponse));
    }

    @Test
    void shouldReturnBatchStatusResponse() throws Exception {
        // Arrange
        BatchStatusResponse batchStatusResponse = BatchStatusResponse.builder()
            .status("SUCCESS")
            .totalRecords(10)
            .validRecords(8)
            .rejectedRecords(2)
            .startedAt(LocalDateTime.of(2025, 1, 15, 10, 0))
            .finishedAt(LocalDateTime.of(2025, 1, 15, 10, 5))
            .message("anyMessage")
            .build();

        when(batchService.status()).thenReturn(batchStatusResponse);

        // Act & Assert
        String expectedJsonResponse = """
            {
              "status": "SUCCESS",
              "totalRecords": 10,
              "validRecords": 8,
              "rejectedRecords": 2,
              "message": "anyMessage",
              "startedAt": "2025-01-15T10:00:00",
              "finishedAt": "2025-01-15T10:05:00"
            }
            """;

        mockMvc.perform(get("/batch/status"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON))
            .andExpect(content().json(expectedJsonResponse));
    }
}
