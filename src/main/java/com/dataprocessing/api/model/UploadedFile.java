package com.dataprocessing.api.model;

import lombok.Builder;

import java.time.LocalDateTime;

@Builder
public record UploadedFile(
    Long id,
    String filename,
    String mimeType,
    byte[] content,
    String status,
    LocalDateTime uploadedAt
) {
}
