package com.dataprocessing.api.service;

import com.dataprocessing.api.client.BatchClient;
import com.dataprocessing.api.dto.batch.BatchRunResponse;
import com.dataprocessing.api.dto.batch.BatchStatusResponse;
import com.dataprocessing.api.model.BatchSchedule;
import com.dataprocessing.api.repository.BatchScheduleRepository;
import com.dataprocessing.api.scheduler.BatchScheduler;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BatchServiceTest {

    @Mock
    private BatchClient batchClient;

    @Mock
    private BatchScheduleRepository batchScheduleRepository;

    @Mock
    private BatchScheduler batchScheduler;

    @InjectMocks
    private BatchService batchService;

    @Test
    void shouldRunBatchAndRecordExecution_whenScheduleExists() {
        // Arrange
        BatchRunResponse clientBatchRunResponse = new BatchRunResponse("completed", 3);

        BatchSchedule batchSchedule = BatchSchedule.builder()
            .id(1L)
            .enabled(true)
            .scheduleType("CRON")
            .cronExpression("0 0 * * * *")
            .build();

        when(batchClient.run()).thenReturn(clientBatchRunResponse);
        when(batchScheduleRepository.findCurrent()).thenReturn(Optional.of(batchSchedule));

        // Act
        BatchRunResponse serviceBatchRunResponse = batchService.run();

        // Assert
        assertThat(serviceBatchRunResponse).isEqualTo(clientBatchRunResponse);

        InOrder inOrder = inOrder(batchClient, batchScheduleRepository, batchScheduler);
        inOrder.verify(batchClient).run();
        inOrder.verify(batchScheduleRepository).findCurrent();
        inOrder.verify(batchScheduler).recordExecution(eq(batchSchedule), any(LocalDateTime.class));
        inOrder.verifyNoMoreInteractions();
    }

    @Test
    void shouldRunBatchWithoutRecordingExecution_whenNoScheduleExists() {
        // Arrange
        BatchRunResponse clientBatchRunResponse = new BatchRunResponse("completed", 0);

        when(batchClient.run()).thenReturn(clientBatchRunResponse);
        when(batchScheduleRepository.findCurrent()).thenReturn(Optional.empty());

        // Act
        BatchRunResponse serviceBatchRunResponse = batchService.run();

        // Assert
        assertThat(serviceBatchRunResponse).isEqualTo(clientBatchRunResponse);

        InOrder inOrder = inOrder(batchClient, batchScheduleRepository, batchScheduler);
        inOrder.verify(batchClient).run();
        inOrder.verify(batchScheduleRepository).findCurrent();
        inOrder.verifyNoMoreInteractions();
    }

    @Test
    void shouldReturnBatchStatus() {
        // Arrange
        BatchStatusResponse clientBatchRunResponse = BatchStatusResponse.builder()
            .status("SUCCESS")
            .totalRecords(10)
            .validRecords(8)
            .rejectedRecords(2)
            .build();

        when(batchClient.status()).thenReturn(clientBatchRunResponse);

        // Act
        BatchStatusResponse serviceBatchRunResponse = batchService.status();

        // Assert
        assertThat(serviceBatchRunResponse).isEqualTo(clientBatchRunResponse);
    }
}
