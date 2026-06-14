package com.dataprocessing.api.client;

import com.dataprocessing.api.ApiConfigurationTests;
import com.dataprocessing.api.config.BatchClientConfig;
import com.dataprocessing.api.config.BatchProperties;
import com.dataprocessing.api.dto.batch.BatchRunResponse;
import com.dataprocessing.api.dto.batch.BatchStatusResponse;
import com.dataprocessing.api.exception.BatchUnavailableException;
import com.github.tomakehurst.wiremock.junit5.WireMockTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.web.client.RestClientException;

import java.time.LocalDateTime;

import static com.github.tomakehurst.wiremock.client.WireMock.get;
import static com.github.tomakehurst.wiremock.client.WireMock.ok;
import static com.github.tomakehurst.wiremock.client.WireMock.post;
import static com.github.tomakehurst.wiremock.client.WireMock.serviceUnavailable;
import static com.github.tomakehurst.wiremock.client.WireMock.stubFor;
import static com.github.tomakehurst.wiremock.client.WireMock.urlPathEqualTo;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest(classes = {BatchClient.class, ApiConfigurationTests.class, BatchClientConfig.class})
@EnableConfigurationProperties(BatchProperties.class)
@ActiveProfiles("test")
@WireMockTest(httpPort = 8090)
class BatchClientTest {

    @Autowired
    private BatchClient batchClient;

    @Test
    void shouldReturnBatchRunResponse_whenRunSucceeds() {
        // Arrange
        stubFor(post(urlPathEqualTo("/batch/run"))
            .willReturn(ok()
                .withHeader("Content-Type", "application/json")
                .withBody("""
                    {
                      "status": "completed",
                      "processedFiles": 3
                    }
                    """)));

        // Act
        BatchRunResponse batchRunResponse = batchClient.run();

        // Assert
        BatchRunResponse expectedBatchRunResponse = new BatchRunResponse("completed", 3);

        assertThat(batchRunResponse).isEqualTo(expectedBatchRunResponse);
    }

    @Test
    void shouldThrowBatchUnavailableException_whenRunReturnsServiceUnavailable() {
        // Arrange
        stubFor(post(urlPathEqualTo("/batch/run"))
            .willReturn(serviceUnavailable()));

        // Act & Assert
        assertThatThrownBy(batchClient::run)
            .isInstanceOf(BatchUnavailableException.class)
            .hasCauseInstanceOf(RestClientException.class)
            .hasMessage("Batch service is unavailable");
    }

    @Test
    void shouldReturnBatchStatusResponse_whenStatusSucceeds() {
        // Arrange
        stubFor(get(urlPathEqualTo("/batch/status"))
            .willReturn(ok()
                .withHeader("Content-Type", "application/json")
                .withBody("""
                    {
                      "status": "SUCCESS",
                      "totalRecords": 10,
                      "validRecords": 8,
                      "rejectedRecords": 2,
                      "startedAt": "2025-01-15T10:00:00",
                      "finishedAt": "2025-01-15T10:05:00",
                      "message": "anyMessage"
                    }
                    """)));

        // Act
        BatchStatusResponse batchStatusResponse = batchClient.status();

        // Assert
        BatchStatusResponse expectedBatchStatusResponse = BatchStatusResponse.builder()
            .status("SUCCESS")
            .totalRecords(10)
            .validRecords(8)
            .rejectedRecords(2)
            .startedAt(LocalDateTime.of(2025, 1, 15, 10, 0))
            .finishedAt(LocalDateTime.of(2025, 1, 15, 10, 5))
            .message("anyMessage")
            .build();

        assertThat(batchStatusResponse).isEqualTo(expectedBatchStatusResponse);
    }

    @Test
    void shouldThrowBatchUnavailableException_whenStatusReturnsServiceUnavailable() {
        // Arrange
        stubFor(get(urlPathEqualTo("/batch/status"))
            .willReturn(serviceUnavailable()));

        // Act & Assert
        assertThatThrownBy(batchClient::status)
            .isInstanceOf(BatchUnavailableException.class)
            .hasCauseInstanceOf(RestClientException.class)
            .hasMessage("Batch service is unavailable");
    }
}
