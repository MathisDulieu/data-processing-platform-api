package com.dataprocessing.api.dto.batch;

public record BatchRunResponse(
    String status,
    int processedFiles
) {
}
