package com.dataprocessing.api.service;

import com.dataprocessing.api.dto.scheduler.BatchScheduleRequest;
import com.dataprocessing.api.dto.scheduler.BatchScheduleResponse;
import com.dataprocessing.api.dto.scheduler.BatchScheduleStatusResponse;
import com.dataprocessing.api.exception.BatchScheduleException;
import com.dataprocessing.api.model.BatchSchedule;
import com.dataprocessing.api.repository.BatchScheduleRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BatchScheduleServiceTest {

    @Mock
    private BatchScheduleRepository batchScheduleRepository;

    @InjectMocks
    private BatchScheduleService batchScheduleService;

    private final BatchSchedule currentBatchSchedule = getCurrentBatchSchedule();

    @Test
    void shouldReturnCurrentScheduleStatus() {
        // Arrange
        when(batchScheduleRepository.findCurrent()).thenReturn(Optional.of(currentBatchSchedule));

        // Act
        BatchScheduleStatusResponse batchScheduleStatusResponse = batchScheduleService.findCurrent();

        // Assert
        BatchScheduleStatusResponse expectedBatchScheduleStatusResponse = BatchScheduleStatusResponse.builder()
            .enabled(true)
            .scheduleType("CRON")
            .cronExpression("0 0 * * * *")
            .fixedDelayMs(null)
            .lastExecutionAt(LocalDateTime.of(2025, 1, 15, 10, 0))
            .nextExecutionAt(LocalDateTime.of(2025, 1, 15, 11, 0))
            .build();

        assertThat(batchScheduleStatusResponse).isEqualTo(expectedBatchScheduleStatusResponse);
    }

    @Test
    void shouldThrowBatchScheduleException_whenNoScheduleExistsOnFindCurrent() {
        // Arrange
        when(batchScheduleRepository.findCurrent()).thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(batchScheduleService::findCurrent)
            .isInstanceOf(BatchScheduleException.class)
            .hasMessage("No batch schedule configuration found");
    }

    @Test
    void shouldUpdateSchedule_withCronExpression() {
        // Arrange
        BatchSchedule updatedBatchSchedule = BatchSchedule.builder()
            .id(1L)
            .enabled(true)
            .scheduleType("CRON")
            .cronExpression("0 30 * * * *")
            .fixedDelayMs(null)
            .updatedAt(LocalDateTime.of(2025, 1, 15, 12, 0))
            .build();

        when(batchScheduleRepository.findCurrent())
            .thenReturn(Optional.of(currentBatchSchedule))
            .thenReturn(Optional.of(updatedBatchSchedule));

        BatchScheduleRequest batchScheduleRequest = BatchScheduleRequest.builder()
            .enabled(true)
            .scheduleType("CRON")
            .cronExpression("0 30 * * * *")
            .build();

        // Act
        BatchScheduleResponse batchScheduleResponse = batchScheduleService.update(batchScheduleRequest);

        // Assert
        BatchSchedule expectedBatchSchedule = BatchSchedule.builder()
            .id(1L)
            .enabled(true)
            .scheduleType("CRON")
            .cronExpression("0 30 * * * *")
            .fixedDelayMs(null)
            .build();

        InOrder inOrder = inOrder(batchScheduleRepository);
        inOrder.verify(batchScheduleRepository).findCurrent();
        inOrder.verify(batchScheduleRepository).update(expectedBatchSchedule);
        inOrder.verify(batchScheduleRepository).findCurrent();
        inOrder.verifyNoMoreInteractions();

        BatchScheduleResponse expectedBatchScheduleResponse = BatchScheduleResponse.builder()
            .id(1L)
            .enabled(true)
            .scheduleType("CRON")
            .cronExpression("0 30 * * * *")
            .fixedDelayMs(null)
            .updatedAt(LocalDateTime.of(2025, 1, 15, 12, 0))
            .build();

        assertThat(batchScheduleResponse).isEqualTo(expectedBatchScheduleResponse);
    }

    @Test
    void shouldUpdateSchedule_withFixedDelay() {
        // Arrange
        BatchSchedule updatedBatchSchedule = BatchSchedule.builder()
            .id(1L)
            .enabled(true)
            .scheduleType("FIXED_DELAY")
            .cronExpression(null)
            .fixedDelayMs(60000L)
            .updatedAt(LocalDateTime.of(2025, 1, 15, 12, 0))
            .build();

        when(batchScheduleRepository.findCurrent())
            .thenReturn(Optional.of(currentBatchSchedule))
            .thenReturn(Optional.of(updatedBatchSchedule));

        BatchScheduleRequest batchScheduleRequest = BatchScheduleRequest.builder()
            .enabled(true)
            .scheduleType("FIXED_DELAY")
            .fixedDelayMs(60000L)
            .build();

        // Act
        BatchScheduleResponse batchScheduleResponse = batchScheduleService.update(batchScheduleRequest);

        // Assert
        BatchSchedule expectedBatchSchedule = BatchSchedule.builder()
            .id(1L)
            .enabled(true)
            .scheduleType("FIXED_DELAY")
            .cronExpression(null)
            .fixedDelayMs(60000L)
            .build();

        InOrder inOrder = inOrder(batchScheduleRepository);
        inOrder.verify(batchScheduleRepository).findCurrent();
        inOrder.verify(batchScheduleRepository).update(expectedBatchSchedule);
        inOrder.verify(batchScheduleRepository).findCurrent();
        inOrder.verifyNoMoreInteractions();

        BatchScheduleResponse expectedBatchScheduleResponse = BatchScheduleResponse.builder()
            .id(1L)
            .enabled(true)
            .scheduleType("FIXED_DELAY")
            .cronExpression(null)
            .fixedDelayMs(60000L)
            .updatedAt(LocalDateTime.of(2025, 1, 15, 12, 0))
            .build();

        assertThat(batchScheduleResponse).isEqualTo(expectedBatchScheduleResponse);
    }

    @Test
    void shouldUpdateSchedule_whenDisabled() {
        // Arrange
        BatchSchedule updatedBatchSchedule = BatchSchedule.builder()
            .id(1L)
            .enabled(false)
            .scheduleType("CRON")
            .cronExpression("0 0 * * * *")
            .fixedDelayMs(null)
            .updatedAt(LocalDateTime.of(2025, 1, 15, 12, 0))
            .build();

        when(batchScheduleRepository.findCurrent())
            .thenReturn(Optional.of(currentBatchSchedule))
            .thenReturn(Optional.of(updatedBatchSchedule));

        BatchScheduleRequest request = BatchScheduleRequest.builder()
            .enabled(false)
            .build();

        // Act
        BatchScheduleResponse batchScheduleResponse = batchScheduleService.update(request);

        // Assert
        BatchSchedule expectedBatchSchedule = BatchSchedule.builder()
            .id(1L)
            .enabled(false)
            .scheduleType(null)
            .cronExpression(null)
            .fixedDelayMs(null)
            .build();

        InOrder inOrder = inOrder(batchScheduleRepository);
        inOrder.verify(batchScheduleRepository).findCurrent();
        inOrder.verify(batchScheduleRepository).update(expectedBatchSchedule);
        inOrder.verify(batchScheduleRepository).findCurrent();
        inOrder.verifyNoMoreInteractions();

        BatchScheduleResponse expectedBatchScheduleResponse = BatchScheduleResponse.builder()
            .id(1L)
            .enabled(false)
            .scheduleType("CRON")
            .cronExpression("0 0 * * * *")
            .fixedDelayMs(null)
            .updatedAt(LocalDateTime.of(2025, 1, 15, 12, 0))
            .build();

        assertThat(batchScheduleResponse).isEqualTo(expectedBatchScheduleResponse);
    }

    @ParameterizedTest
    @NullAndEmptySource
    void shouldThrowBatchScheduleException_whenScheduleTypeIsMissingOrBlank(String scheduleType) {
        // Arrange
        BatchScheduleRequest batchScheduleRequest = BatchScheduleRequest.builder()
            .enabled(true)
            .scheduleType(scheduleType)
            .build();

        // Act & Assert
        assertThatThrownBy(() -> batchScheduleService.update(batchScheduleRequest))
            .isInstanceOf(BatchScheduleException.class)
            .hasMessage("scheduleType must be given when schedule is enabled");
    }

    @ParameterizedTest
    @NullAndEmptySource
    void shouldThrowBatchScheduleException_whenCronExpressionIsMissingOrBlank(String cronExpression) {
        // Arrange
        BatchScheduleRequest batchScheduleRequest = BatchScheduleRequest.builder()
            .enabled(true)
            .scheduleType("CRON")
            .cronExpression(cronExpression)
            .build();

        // Act & Assert
        assertThatThrownBy(() -> batchScheduleService.update(batchScheduleRequest))
            .isInstanceOf(BatchScheduleException.class)
            .hasMessage("cronExpression must be given for CRON schedule");
    }

    @Test
    void shouldThrowBatchScheduleException_whenCronExpressionIsInvalid() {
        // Arrange
        BatchScheduleRequest batchScheduleRequest = BatchScheduleRequest.builder()
            .enabled(true)
            .scheduleType("CRON")
            .cronExpression("invalid-cron-expression")
            .build();

        // Act & Assert
        assertThatThrownBy(() -> batchScheduleService.update(batchScheduleRequest))
            .isInstanceOf(BatchScheduleException.class)
            .hasMessage("Invalid cron expression: invalid-cron-expression");
    }

    @Test
    void shouldThrowBatchScheduleException_whenFixedDelayIsNull() {
        // Arrange
        BatchScheduleRequest batchScheduleRequest = BatchScheduleRequest.builder()
            .enabled(true)
            .scheduleType("FIXED_DELAY")
            .fixedDelayMs(null)
            .build();

        // Act & Assert
        assertThatThrownBy(() -> batchScheduleService.update(batchScheduleRequest))
            .isInstanceOf(BatchScheduleException.class)
            .hasMessage("fixedDelayMs must be greater than 0 for FIXED_DELAY schedule");
    }

    @ParameterizedTest
    @ValueSource(longs = {0L, -1L})
    void shouldThrowBatchScheduleException_whenFixedDelayIsLessOrEqualToZero(long fixedDelayMs) {
        // Arrange
        BatchScheduleRequest batchScheduleRequest = BatchScheduleRequest.builder()
            .enabled(true)
            .scheduleType("FIXED_DELAY")
            .fixedDelayMs(fixedDelayMs)
            .build();

        // Act & Assert
        assertThatThrownBy(() -> batchScheduleService.update(batchScheduleRequest))
            .isInstanceOf(BatchScheduleException.class)
            .hasMessage("fixedDelayMs must be greater than 0 for FIXED_DELAY schedule");
    }

    @Test
    void shouldThrowBatchScheduleException_whenScheduleTypeIsUnsupported() {
        // Arrange
        BatchScheduleRequest batchScheduleRequest = BatchScheduleRequest.builder()
            .enabled(true)
            .scheduleType("UNKNOWN")
            .build();

        // Act & Assert
        assertThatThrownBy(() -> batchScheduleService.update(batchScheduleRequest))
            .isInstanceOf(BatchScheduleException.class)
            .hasMessage("Unsupported schedule type: UNKNOWN");
    }

    @Test
    void shouldThrowBatchScheduleException_whenNoScheduleExistsOnUpdate() {
        // Arrange
        when(batchScheduleRepository.findCurrent()).thenReturn(Optional.empty());

        BatchScheduleRequest batchScheduleRequest = BatchScheduleRequest.builder()
            .enabled(false)
            .build();

        // Act & Assert
        assertThatThrownBy(() -> batchScheduleService.update(batchScheduleRequest))
            .isInstanceOf(BatchScheduleException.class)
            .hasMessage("No batch schedule configuration found");
    }

    @Test
    void shouldDisableSchedule() {
        // Arrange
        BatchSchedule disabledBatchSchedule = BatchSchedule.builder()
            .id(1L)
            .enabled(false)
            .scheduleType("CRON")
            .cronExpression("0 0 * * * *")
            .fixedDelayMs(null)
            .updatedAt(LocalDateTime.of(2025, 1, 15, 12, 0))
            .build();

        when(batchScheduleRepository.findCurrent())
            .thenReturn(Optional.of(currentBatchSchedule))
            .thenReturn(Optional.of(disabledBatchSchedule));

        // Act
        BatchScheduleResponse batchScheduleResponse = batchScheduleService.disable();

        // Assert
        BatchSchedule expectedBatchSchedule = BatchSchedule.builder()
            .id(1L)
            .enabled(false)
            .scheduleType("CRON")
            .cronExpression("0 0 * * * *")
            .fixedDelayMs(null)
            .build();

        InOrder inOrder = inOrder(batchScheduleRepository);
        inOrder.verify(batchScheduleRepository).findCurrent();
        inOrder.verify(batchScheduleRepository).update(expectedBatchSchedule);
        inOrder.verify(batchScheduleRepository).findCurrent();
        inOrder.verifyNoMoreInteractions();

        BatchScheduleResponse expectedBatchScheduleResponse = BatchScheduleResponse.builder()
            .id(1L)
            .enabled(false)
            .scheduleType("CRON")
            .cronExpression("0 0 * * * *")
            .fixedDelayMs(null)
            .updatedAt(LocalDateTime.of(2025, 1, 15, 12, 0))
            .build();

        assertThat(batchScheduleResponse).isEqualTo(expectedBatchScheduleResponse);
    }

    @Test
    void shouldThrowBatchScheduleException_whenNoScheduleExistsOnDisable() {
        // Arrange
        when(batchScheduleRepository.findCurrent()).thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(batchScheduleService::disable)
            .isInstanceOf(BatchScheduleException.class)
            .hasMessage("No batch schedule configuration found");
    }

    private static BatchSchedule getCurrentBatchSchedule() {
        return BatchSchedule.builder()
            .id(1L)
            .enabled(true)
            .scheduleType("CRON")
            .cronExpression("0 0 * * * *")
            .fixedDelayMs(null)
            .lastExecutionAt(LocalDateTime.of(2025, 1, 15, 10, 0))
            .nextExecutionAt(LocalDateTime.of(2025, 1, 15, 11, 0))
            .updatedAt(LocalDateTime.of(2025, 1, 15, 9, 0))
            .build();
    }
}
