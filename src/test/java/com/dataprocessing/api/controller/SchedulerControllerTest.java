package com.dataprocessing.api.controller;

import com.dataprocessing.api.dto.scheduler.BatchScheduleRequest;
import com.dataprocessing.api.dto.scheduler.BatchScheduleResponse;
import com.dataprocessing.api.dto.scheduler.BatchScheduleStatusResponse;
import com.dataprocessing.api.service.BatchScheduleService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(SchedulerController.class)
@ActiveProfiles("test")
class SchedulerControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private BatchScheduleService batchScheduleService;

    @Test
    void shouldReturnCurrentSchedulerConfiguration() throws Exception {
        // Arrange
        BatchScheduleStatusResponse batchScheduleStatusResponse = BatchScheduleStatusResponse.builder()
            .enabled(true)
            .scheduleType("CRON")
            .cronExpression("0 0 * * * *")
            .fixedDelayMs(null)
            .lastExecutionAt(LocalDateTime.of(2025, 1, 15, 10, 0))
            .nextExecutionAt(LocalDateTime.of(2025, 1, 15, 11, 0))
            .build();

        when(batchScheduleService.findCurrent()).thenReturn(batchScheduleStatusResponse);

        // Act & Assert
        String expectedJsonResponse = """
            {
              "enabled": true,
              "scheduleType": "CRON",
              "cronExpression": "0 0 * * * *",
              "fixedDelayMs": null,
              "lastExecutionAt": "2025-01-15T10:00:00",
              "nextExecutionAt": "2025-01-15T11:00:00"
            }
            """;

        mockMvc.perform(get("/batch/schedule"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON))
            .andExpect(content().json(expectedJsonResponse));
    }

    @Test
    void shouldUpdateSchedulerConfiguration() throws Exception {
        // Arrange
        BatchScheduleResponse batchScheduleResponse = BatchScheduleResponse.builder()
            .id(1L)
            .enabled(true)
            .scheduleType("FIXED_DELAY")
            .cronExpression(null)
            .fixedDelayMs(60000L)
            .updatedAt(LocalDateTime.of(2025, 1, 15, 10, 0))
            .build();

        when(batchScheduleService.update(any())).thenReturn(batchScheduleResponse);

        // Act & Assert
        BatchScheduleRequest batchScheduleRequest = BatchScheduleRequest.builder()
            .enabled(true)
            .scheduleType("FIXED_DELAY")
            .fixedDelayMs(60000L)
            .build();

        String requestBody = """
            {
              "enabled": true,
              "scheduleType": "FIXED_DELAY",
              "fixedDelayMs": 60000
            }
            """;

        String expectedJsonResponse = """
            {
              "id": 1,
              "enabled": true,
              "scheduleType": "FIXED_DELAY",
              "cronExpression": null,
              "fixedDelayMs": 60000,
              "updatedAt": "2025-01-15T10:00:00"
            }
            """;

        mockMvc.perform(put("/batch/schedule")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON))
            .andExpect(content().json(expectedJsonResponse));

        verify(batchScheduleService).update(batchScheduleRequest);
    }

    @Test
    void shouldReturnBadRequest_whenRequestIsNotValid() throws Exception {
        // Arrange

        // Act & Assert
        String requestBody = """
            {
              "scheduleType": "FIXED_DELAY",
              "fixedDelayMs": 60000
            }
            """;

        mockMvc.perform(put("/batch/schedule")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody))
            .andExpect(status().isBadRequest())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON));

        verifyNoInteractions(batchScheduleService);
    }

    @Test
    void shouldDisableScheduler() throws Exception {
        // Arrange
        BatchScheduleResponse batchScheduleResponse = BatchScheduleResponse.builder()
            .id(1L)
            .enabled(false)
            .scheduleType("FIXED_DELAY")
            .cronExpression(null)
            .fixedDelayMs(60000L)
            .updatedAt(LocalDateTime.of(2025, 1, 15, 10, 0))
            .build();

        when(batchScheduleService.disable()).thenReturn(batchScheduleResponse);

        // Act & Assert
        String expectedJsonResponse = """
            {
              "id": 1,
              "enabled": false,
              "scheduleType": "FIXED_DELAY",
              "cronExpression": null,
              "fixedDelayMs": 60000,
              "updatedAt": "2025-01-15T10:00:00"
            }
            """;

        mockMvc.perform(delete("/batch/schedule"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON))
            .andExpect(content().json(expectedJsonResponse));
    }
}
