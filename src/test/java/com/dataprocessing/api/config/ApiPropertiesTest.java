package com.dataprocessing.api.config;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.List;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThatNoException;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.params.provider.Arguments.arguments;

class ApiPropertiesTest {

    @Test
    void shouldNotThrow_whenAllPropertiesAreValid() {
        // Arrange
        ApiProperties properties = new ApiProperties(1024L, List.of("image/png", "image/jpeg"));

        // Act & Assert
        assertThatNoException().isThrownBy(properties::afterPropertiesSet);
    }

    @ParameterizedTest
    @MethodSource("invalidProperties")
    void shouldThrowIllegalArgumentException_whenRequiredPropertyIsMissingOrInvalid(Long maxFileSizeBytes, List<String> allowedMimeTypes, String expectedMessage) {
        // Arrange
        ApiProperties properties = new ApiProperties(maxFileSizeBytes, allowedMimeTypes);

        // Act & Assert
        assertThatThrownBy(properties::afterPropertiesSet)
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining(expectedMessage);
    }

    private static Stream<Arguments> invalidProperties() {
        return Stream.of(
            arguments(null, List.of("image/png"), "api.upload.max-file-size-bytes must be greater than 0"),
            arguments(0L, List.of("image/png"), "api.upload.max-file-size-bytes must be greater than 0"),
            arguments(-1L, List.of("image/png"), "api.upload.max-file-size-bytes must be greater than 0"),
            arguments(1024L, null, "api.upload.allowed-mime-types must be given"),
            arguments(1024L, List.of(), "api.upload.allowed-mime-types must be given"),
            arguments(1024L, List.of("image/png", " "), "api.upload.allowed-mime-types must not contain null or blank values"),
            arguments(1024L, List.of("image/png", ""), "api.upload.allowed-mime-types must not contain null or blank values")
        );
    }
}
