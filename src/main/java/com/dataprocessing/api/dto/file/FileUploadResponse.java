package com.dataprocessing.api.dto.file;

import lombok.Builder;

@Builder
public record FileUploadResponse(
    Long id,
    String filename,
    String status
) {
}
