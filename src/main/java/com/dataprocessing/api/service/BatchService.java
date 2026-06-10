package com.dataprocessing.api.service;

import com.dataprocessing.api.client.BatchClient;
import com.dataprocessing.api.dto.batch.BatchRunResponse;
import com.dataprocessing.api.dto.batch.BatchStatusResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class BatchService {

    private final BatchClient batchClient;

    public BatchRunResponse run() {
        return batchClient.run();
    }

    public BatchStatusResponse status() {
        return batchClient.status();
    }
}
