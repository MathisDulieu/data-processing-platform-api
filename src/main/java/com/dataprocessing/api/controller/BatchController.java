package com.dataprocessing.api.controller;

import com.dataprocessing.api.dto.batch.BatchRunResponse;
import com.dataprocessing.api.dto.batch.BatchStatusResponse;
import com.dataprocessing.api.service.BatchService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/batch")
@RequiredArgsConstructor
@Tag(
    name = "Batch",
    description = "Operations related to batch execution and monitoring"
)
public class BatchController {

    private final BatchService batchService;

    @PostMapping("/run")
    @Operation(
        summary = "Run batch",
        description = "Triggers a batch execution and processes all files currently marked as PENDING or RETRY."
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Batch executed successfully"),
        @ApiResponse(responseCode = "503", description = "Batch service is unavailable"),
        @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<BatchRunResponse> run() {
        return ResponseEntity.ok(batchService.run());
    }

    @GetMapping("/status")
    @Operation(
        summary = "Get batch status",
        description = "Returns information about the latest batch execution."
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Batch status retrieved successfully"),
        @ApiResponse(responseCode = "503", description = "Batch service is unavailable"),
        @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<BatchStatusResponse> status() {
        return ResponseEntity.ok(batchService.status());
    }
}
