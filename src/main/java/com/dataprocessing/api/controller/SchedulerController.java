package com.dataprocessing.api.controller;

import com.dataprocessing.api.dto.batch.BatchRunResponse;
import com.dataprocessing.api.dto.scheduler.BatchScheduleRequest;
import com.dataprocessing.api.dto.scheduler.BatchScheduleResponse;
import com.dataprocessing.api.dto.scheduler.BatchScheduleStatusResponse;
import com.dataprocessing.api.service.BatchScheduleService;
import com.dataprocessing.api.service.BatchService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/batch/schedule")
@RequiredArgsConstructor
public class SchedulerController {

    private final BatchScheduleService batchScheduleService;
    private final BatchService batchService;

    @GetMapping
    public ResponseEntity<BatchScheduleStatusResponse> findCurrent() {
        return ResponseEntity.ok(batchScheduleService.findCurrent());
    }

    @PutMapping
    public ResponseEntity<BatchScheduleResponse> update(@Valid @RequestBody final BatchScheduleRequest request) {
        return ResponseEntity.ok(batchScheduleService.update(request));
    }

    @DeleteMapping
    public ResponseEntity<BatchScheduleResponse> disable() {
        return ResponseEntity.ok(batchScheduleService.disable());
    }

    @PostMapping("/run-now")
    public ResponseEntity<BatchRunResponse> runNow() {
        return ResponseEntity.ok(batchService.run());
    }
}
