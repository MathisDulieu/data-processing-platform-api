package com.dataprocessing.api.controller;

import com.dataprocessing.api.dto.batch.BatchRunResponse;
import com.dataprocessing.api.dto.batch.BatchStatusResponse;
import com.dataprocessing.api.service.BatchService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/batch")
@RequiredArgsConstructor
public class BatchController {

    private final BatchService batchService;

    @PostMapping("/run")
    public ResponseEntity<BatchRunResponse> run() {
        return ResponseEntity.ok(batchService.run());
    }

    @GetMapping("/status")
    public ResponseEntity<BatchStatusResponse> status() {
        return ResponseEntity.ok(batchService.status());
    }
}
