package com.dataprocessing.api.dto.file;

import lombok.Builder;

import java.time.LocalDateTime;

@Builder
public record FileResponse(
    Long id,
    String filename,
    String status,
    LocalDateTime uploadedAt
) {
}
