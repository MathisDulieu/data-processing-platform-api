package com.dataprocessing.api.scheduler;

import com.dataprocessing.api.client.BatchClient;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class BatchScheduler {

    private final BatchClient batchClient;
    private final BatchSchedulerProperties batchSchedulerProperties;

    @Scheduled(fixedDelayString = "${api.scheduler.default-fixed-delay-ms:60000}")
    public void run() {
        if (!Boolean.TRUE.equals(batchSchedulerProperties.enabled())) {
            return;
        }

        batchClient.run();
    }
}
