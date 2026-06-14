package com.dataprocessing.api.service;

import com.dataprocessing.api.client.BatchClient;
import com.dataprocessing.api.dto.batch.BatchRunResponse;
import com.dataprocessing.api.dto.batch.BatchStatusResponse;
import com.dataprocessing.api.repository.BatchScheduleRepository;
import com.dataprocessing.api.scheduler.BatchScheduler;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class BatchService {

    private final BatchClient batchClient;
    private final BatchScheduleRepository batchScheduleRepository;
    private final BatchScheduler batchScheduler;

    public BatchRunResponse run() {
        final BatchRunResponse response = batchClient.run();
        batchScheduleRepository.findCurrent()
            .ifPresent(schedule -> batchScheduler.recordExecution(schedule, LocalDateTime.now()));
        return response;
    }

    public BatchStatusResponse status() {
        return batchClient.status();
    }
}
