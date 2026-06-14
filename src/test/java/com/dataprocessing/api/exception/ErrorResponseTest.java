package com.dataprocessing.api.exception;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ErrorResponseTest {

    @Test
    void shouldBuildErrorResponse() {
        // Arrange

        // Act
        ErrorResponse errorResponse = ErrorResponse.of(400, "Bad request");

        // Assert
        assertThat(errorResponse.status()).isEqualTo(400);
        assertThat(errorResponse.message()).isEqualTo("Bad request");
        assertThat(errorResponse.timestamp()).isNotNull();
    }

}
