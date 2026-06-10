package com.dataprocessing.api.dto.rejected;

import jakarta.validation.constraints.NotBlank;

public record RetryRejectedTransactionRequest(
    @NotBlank
    String reference
) {
}
