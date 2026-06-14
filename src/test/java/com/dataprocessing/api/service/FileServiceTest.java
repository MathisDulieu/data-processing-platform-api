package com.dataprocessing.api.service;

import com.dataprocessing.api.config.ApiProperties;
import com.dataprocessing.api.dto.file.FileDetailsResponse;
import com.dataprocessing.api.dto.file.FileResponse;
import com.dataprocessing.api.dto.file.FileUploadResponse;
import com.dataprocessing.api.exception.FileNotFoundException;
import com.dataprocessing.api.exception.UnsupportedFileTypeException;
import com.dataprocessing.api.model.UploadedFile;
import com.dataprocessing.api.repository.RejectedTransactionRepository;
import com.dataprocessing.api.repository.TransactionRepository;
import com.dataprocessing.api.repository.UploadedFileRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FileServiceTest {

    @Mock
    private UploadedFileRepository uploadedFileRepository;

    @Mock
    private TransactionRepository transactionRepository;

    @Mock
    private RejectedTransactionRepository rejectedTransactionRepository;

    @Mock
    private ApiProperties apiProperties;

    @InjectMocks
    private FileService fileService;

    @Test
    void shouldUploadFile() {
        // Arrange
        MockMultipartFile file = new MockMultipartFile("file", "transactions.csv", "text/csv", "id,label\n1,test".getBytes());

        when(apiProperties.maxFileSizeBytes()).thenReturn(1024L);
        when(apiProperties.allowedMimeTypes()).thenReturn(List.of("text/csv"));
        when(uploadedFileRepository.save(any())).thenReturn(1L);

        // Act
        FileUploadResponse fileUploadResponse = fileService.upload(file);

        // Assert
        FileUploadResponse expectedFileUploadResponse = FileUploadResponse.builder()
            .id(1L)
            .filename("transactions.csv")
            .status("PENDING")
            .build();

        assertThat(fileUploadResponse).isEqualTo(expectedFileUploadResponse);

        InOrder inOrder = inOrder(apiProperties, uploadedFileRepository);
        inOrder.verify(apiProperties).maxFileSizeBytes();
        inOrder.verify(apiProperties).allowedMimeTypes();
        inOrder.verify(uploadedFileRepository).save(any());
        inOrder.verifyNoMoreInteractions();
    }

    @ParameterizedTest
    @MethodSource("nullAndEmptyFiles")
    void shouldThrowIllegalArgumentException_whenFileIsNullOrEmpty(MockMultipartFile file) {
        // Arrange

        // Act & Assert
        assertThatThrownBy(() -> fileService.upload(file))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessage("Uploaded file must not be empty");

        verify(uploadedFileRepository, never()).save(any());
    }

    @Test
    void shouldThrowIllegalArgumentException_whenFileSizeExceedsMaximum() {
        // Arrange
        MockMultipartFile file = new MockMultipartFile("file", "transactions.csv", "text/csv", "id,label\n1,test".getBytes());

        when(apiProperties.maxFileSizeBytes()).thenReturn(1L);

        // Act & Assert
        assertThatThrownBy(() -> fileService.upload(file))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessage("Uploaded file exceeds maximum size");

        verify(uploadedFileRepository, never()).save(any());
    }

    @Test
    void shouldThrowUnsupportedFileTypeException_whenMimeTypeIsNotAllowed() {
        // Arrange
        MockMultipartFile file = new MockMultipartFile("file", "transactions.pdf", "application/pdf", "content".getBytes());

        when(apiProperties.maxFileSizeBytes()).thenReturn(1024L);
        when(apiProperties.allowedMimeTypes()).thenReturn(List.of("text/csv"));

        // Act & Assert
        assertThatThrownBy(() -> fileService.upload(file))
            .isInstanceOf(UnsupportedFileTypeException.class)
            .hasMessage("Unsupported file type: application/pdf");

        verify(uploadedFileRepository, never()).save(any());
    }

    @Test
    void shouldThrowIllegalArgumentException_whenFileCannotBeRead() throws IOException {
        // Arrange
        MultipartFile file = mock(MultipartFile.class);

        when(file.isEmpty()).thenReturn(false);
        when(file.getSize()).thenReturn(100L);
        when(file.getContentType()).thenReturn("text/csv");
        when(file.getBytes()).thenThrow(new IOException("Disk error"));
        when(apiProperties.maxFileSizeBytes()).thenReturn(1024L);
        when(apiProperties.allowedMimeTypes()).thenReturn(List.of("text/csv"));

        // Act & Assert
        assertThatThrownBy(() -> fileService.upload(file))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessage("Unable to read uploaded file")
            .hasCauseInstanceOf(IOException.class);

        verify(uploadedFileRepository, never()).save(any());
    }

    @Test
    void shouldReturnAllFiles() {
        // Arrange
        UploadedFile uploadedFile1 = UploadedFile.builder()
            .id(1L)
            .filename("transactions.csv")
            .status("PENDING")
            .uploadedAt(LocalDateTime.of(2025, 1, 15, 10, 0))
            .build();

        UploadedFile uploadedFile2 = UploadedFile.builder()
            .id(2L)
            .filename("transactions2.csv")
            .status("PROCESSED")
            .uploadedAt(LocalDateTime.of(2025, 1, 16, 10, 0))
            .build();

        when(uploadedFileRepository.findAll()).thenReturn(List.of(uploadedFile1, uploadedFile2));

        // Act
        List<FileResponse> fileResponses = fileService.findAll();

        // Assert
        FileResponse expectedFileResponse1 = FileResponse.builder()
            .id(1L)
            .filename("transactions.csv")
            .status("PENDING")
            .uploadedAt(LocalDateTime.of(2025, 1, 15, 10, 0))
            .build();

        FileResponse expectedFileResponse2 = FileResponse.builder()
            .id(2L)
            .filename("transactions2.csv")
            .status("PROCESSED")
            .uploadedAt(LocalDateTime.of(2025, 1, 16, 10, 0))
            .build();

        assertThat(fileResponses).containsExactly(expectedFileResponse1, expectedFileResponse2);
    }

    @Test
    void shouldReturnFileDetails() {
        // Arrange
        UploadedFile uploadedFile = UploadedFile.builder()
            .id(1L)
            .filename("transactions.csv")
            .mimeType("text/csv")
            .status("PROCESSED")
            .uploadedAt(LocalDateTime.of(2025, 1, 15, 10, 0))
            .build();

        when(uploadedFileRepository.findById(1L)).thenReturn(Optional.of(uploadedFile));
        when(transactionRepository.countByUploadedFileId(1L)).thenReturn(10L);
        when(rejectedTransactionRepository.countByUploadedFileId(1L)).thenReturn(2L);

        // Act
        FileDetailsResponse fileDetailsResponse = fileService.findById(1L);

        // Assert
        FileDetailsResponse expectedFileDetailsResponse = FileDetailsResponse.builder()
            .id(1L)
            .filename("transactions.csv")
            .mimeType("text/csv")
            .status("PROCESSED")
            .uploadedAt(LocalDateTime.of(2025, 1, 15, 10, 0))
            .transactionCount(10L)
            .rejectedTransactionCount(2L)
            .build();

        assertThat(fileDetailsResponse).isEqualTo(expectedFileDetailsResponse);

        InOrder inOrder = inOrder(uploadedFileRepository, transactionRepository, rejectedTransactionRepository);
        inOrder.verify(uploadedFileRepository).findById(1L);
        inOrder.verify(transactionRepository).countByUploadedFileId(1L);
        inOrder.verify(rejectedTransactionRepository).countByUploadedFileId(1L);
        inOrder.verifyNoMoreInteractions();
    }

    @Test
    void shouldThrowFileNotFoundException_whenIdDoesNotExistOnFindById() {
        // Arrange
        when(uploadedFileRepository.findById(any())).thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> fileService.findById(99L))
            .isInstanceOf(FileNotFoundException.class)
            .hasMessage("File not found with id: 99");
    }

    @ParameterizedTest
    @ValueSource(strings = {"PENDING", "FAILED"})
    void shouldDeleteFile_whenStatusIsPendingOrFailed(String status) {
        // Arrange
        UploadedFile uploadedFile = UploadedFile.builder()
            .id(1L)
            .filename("transactions.csv")
            .status(status)
            .build();

        when(uploadedFileRepository.findById(1L)).thenReturn(Optional.of(uploadedFile));

        // Act
        fileService.delete(1L);

        // Assert
        InOrder inOrder = inOrder(uploadedFileRepository);
        inOrder.verify(uploadedFileRepository).findById(1L);
        inOrder.verify(uploadedFileRepository).delete(1L);
        inOrder.verifyNoMoreInteractions();
    }

    @Test
    void shouldThrowIllegalArgumentException_whenDeletingFileWithInvalidStatus() {
        // Arrange
        UploadedFile uploadedFile = UploadedFile.builder()
            .id(1L)
            .filename("transactions.csv")
            .status("PROCESSED")
            .build();

        when(uploadedFileRepository.findById(any())).thenReturn(Optional.of(uploadedFile));

        // Act & Assert
        assertThatThrownBy(() -> fileService.delete(1L))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessage("Only PENDING or FAILED files can be deleted");

        verify(uploadedFileRepository, never()).delete(any());
    }

    @Test
    void shouldThrowFileNotFoundException_whenIdDoesNotExistOnDelete() {
        // Arrange
        when(uploadedFileRepository.findById(any())).thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> fileService.delete(99L))
            .isInstanceOf(FileNotFoundException.class)
            .hasMessage("File not found with id: 99");

        verify(uploadedFileRepository, never()).delete(any());
    }

    private static Stream<MockMultipartFile> nullAndEmptyFiles() {
        return Stream.of(
            null,
            new MockMultipartFile("file", "transactions.csv", "text/csv", new byte[0])
        );
    }
}
