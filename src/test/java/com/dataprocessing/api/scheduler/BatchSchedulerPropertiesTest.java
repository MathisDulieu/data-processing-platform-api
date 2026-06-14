package com.dataprocessing.api.scheduler;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThatNoException;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class BatchSchedulerPropertiesTest {

    @ParameterizedTest
    @ValueSource(booleans = {true, false})
    void shouldNotThrow_whenAllPropertiesAreValid(Boolean enabled) {
        // Arrange
        BatchSchedulerProperties properties = new BatchSchedulerProperties(enabled);

        // Act & Assert
        assertThatNoException().isThrownBy(properties::afterPropertiesSet);
    }

    @ParameterizedTest
    @NullSource
    void shouldThrowIllegalArgumentException_whenEnabledIsNull(Boolean enabled) {
        // Arrange
        BatchSchedulerProperties properties = new BatchSchedulerProperties(enabled);

        // Act & Assert
        assertThatThrownBy(properties::afterPropertiesSet)
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("api.scheduler.enabled must be given");
    }
}
