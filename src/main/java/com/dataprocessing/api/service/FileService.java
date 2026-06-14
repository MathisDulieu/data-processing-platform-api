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
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@Service
@RequiredArgsConstructor
public class FileService {

    private static final String PENDING = "PENDING";
    private static final String FAILED = "FAILED";

    private final UploadedFileRepository uploadedFileRepository;
    private final TransactionRepository transactionRepository;
    private final RejectedTransactionRepository rejectedTransactionRepository;
    private final ApiProperties apiProperties;

    public FileUploadResponse upload(final MultipartFile file) {
        this.validate(file);

        try {
            final UploadedFile uploadedFile = UploadedFile.builder()
                .filename(file.getOriginalFilename())
                .mimeType(file.getContentType())
                .content(file.getBytes())
                .status(PENDING)
                .build();

            final Long id = uploadedFileRepository.save(uploadedFile);

            return FileUploadResponse.builder()
                .id(id)
                .filename(uploadedFile.filename())
                .status(PENDING)
                .build();
        } catch (IOException e) {
            throw new IllegalArgumentException("Unable to read uploaded file", e);
        }
    }

    public List<FileResponse> findAll() {
        return uploadedFileRepository.findAll()
            .stream()
            .map(this::toFileResponse)
            .toList();
    }

    public FileDetailsResponse findById(final Long id) {
        final UploadedFile uploadedFile = uploadedFileRepository.findById(id)
            .orElseThrow(() -> new FileNotFoundException(id));

        return FileDetailsResponse.builder()
            .id(uploadedFile.id())
            .filename(uploadedFile.filename())
            .mimeType(uploadedFile.mimeType())
            .status(uploadedFile.status())
            .uploadedAt(uploadedFile.uploadedAt())
            .transactionCount(transactionRepository.countByUploadedFileId(id))
            .rejectedTransactionCount(rejectedTransactionRepository.countByUploadedFileId(id))
            .build();
    }

    public void delete(final Long id) {
        final UploadedFile uploadedFile = uploadedFileRepository.findById(id)
            .orElseThrow(() -> new FileNotFoundException(id));

        if (!PENDING.equals(uploadedFile.status()) && !FAILED.equals(uploadedFile.status())) {
            throw new IllegalArgumentException("Only PENDING or FAILED files can be deleted");
        }

        uploadedFileRepository.delete(id);
    }

    public void markAsRetry(final Long id) {
        uploadedFileRepository.findById(id)
            .orElseThrow(() -> new FileNotFoundException(id));

        uploadedFileRepository.updateStatus(id, "RETRY");
    }

    private void validate(final MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Uploaded file must not be empty");
        }

        if (file.getSize() > apiProperties.maxFileSizeBytes()) {
            throw new IllegalArgumentException("Uploaded file exceeds maximum size");
        }

        if (!apiProperties.allowedMimeTypes().contains(file.getContentType())) {
            throw new UnsupportedFileTypeException(file.getContentType());
        }
    }

    private FileResponse toFileResponse(final UploadedFile uploadedFile) {
        return FileResponse.builder()
            .id(uploadedFile.id())
            .filename(uploadedFile.filename())
            .status(uploadedFile.status())
            .uploadedAt(uploadedFile.uploadedAt())
            .build();
    }
}
