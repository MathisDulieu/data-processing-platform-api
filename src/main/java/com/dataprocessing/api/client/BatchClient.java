package com.dataprocessing.api.client;

import com.dataprocessing.api.dto.batch.BatchRunResponse;
import com.dataprocessing.api.dto.batch.BatchStatusResponse;
import com.dataprocessing.api.exception.BatchUnavailableException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Component
@RequiredArgsConstructor
public class BatchClient {

    private static final String RUN_URI = "/batch/run";
    private static final String STATUS_URI = "/batch/status";

    private final RestClient batchRestClient;

    public BatchRunResponse run() {
        try {
            return batchRestClient.post()
                .uri(RUN_URI)
                .retrieve()
                .body(BatchRunResponse.class);
        } catch (RestClientException e) {
            throw new BatchUnavailableException("Batch service is unavailable", e);
        }
    }

    public BatchStatusResponse status() {
        try {
            return batchRestClient.get()
                .uri(STATUS_URI)
                .retrieve()
                .body(BatchStatusResponse.class);
        } catch (RestClientException e) {
            throw new BatchUnavailableException("Batch service is unavailable", e);
        }
    }
}
