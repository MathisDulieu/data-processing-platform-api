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

class CorsPropertiesTest {

    @Test
    void shouldNotThrow_whenAllPropertiesAreValid() {
        // Arrange
        CorsProperties properties = new CorsProperties(List.of("https://example.com", "https://other.com"));

        // Act & Assert
        assertThatNoException().isThrownBy(properties::afterPropertiesSet);
    }

    @ParameterizedTest
    @MethodSource("invalidProperties")
    void shouldThrowIllegalArgumentException_whenAllowedOriginsIsMissingOrContainsBlankValues(List<String> allowedOrigins, String expectedMessage) {
        // Arrange
        CorsProperties properties = new CorsProperties(allowedOrigins);

        // Act & Assert
        assertThatThrownBy(properties::afterPropertiesSet)
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining(expectedMessage);
    }

    private static Stream<Arguments> invalidProperties() {
        return Stream.of(
            arguments(null, "api.cors.allowed-origins must be given"),
            arguments(List.of(), "api.cors.allowed-origins must be given"),
            arguments(List.of(""), "api.cors.allowed-origins must not contain null or blank values"),
            arguments(List.of(" "), "api.cors.allowed-origins must not contain null or blank values"),
            arguments(List.of("https://example.com", ""), "api.cors.allowed-origins must not contain null or blank values"),
            arguments(List.of("https://example.com", " "), "api.cors.allowed-origins must not contain null or blank values")
        );
    }
}
