package com.dataprocessing.api.config;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;

import static org.assertj.core.api.Assertions.assertThatNoException;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class BatchPropertiesTest {

    @Test
    void shouldNotThrow_whenAllPropertiesAreValid() {
        // Arrange
        BatchProperties properties = new BatchProperties("http://localhost:8080");

        // Act & Assert
        assertThatNoException().isThrownBy(properties::afterPropertiesSet);
    }

    @ParameterizedTest
    @NullAndEmptySource
    void shouldThrowIllegalArgumentException_whenBaseUrlIsMissingOrBlank(String baseUrl) {
        // Arrange
        BatchProperties properties = new BatchProperties(baseUrl);

        // Act & Assert
        assertThatThrownBy(properties::afterPropertiesSet)
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("api.batch.base-url must be given");
    }
}
