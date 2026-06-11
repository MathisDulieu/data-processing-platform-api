package com.dataprocessing.api.controller;

import com.dataprocessing.api.dto.batch.BatchRunResponse;
import com.dataprocessing.api.dto.scheduler.BatchScheduleRequest;
import com.dataprocessing.api.dto.scheduler.BatchScheduleResponse;
import com.dataprocessing.api.dto.scheduler.BatchScheduleStatusResponse;
import com.dataprocessing.api.service.BatchScheduleService;
import com.dataprocessing.api.service.BatchService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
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
@Tag(
    name = "Batch Scheduler",
    description = "Batch scheduling configuration and execution"
)
public class SchedulerController {

    private final BatchScheduleService batchScheduleService;
    private final BatchService batchService;

    @GetMapping
    @Operation(
        summary = "Get scheduler configuration",
        description = "Returns the current batch scheduling configuration."
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Scheduler configuration retrieved successfully"),
        @ApiResponse(responseCode = "400", description = "Scheduler configuration is invalid or missing"),
        @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<BatchScheduleStatusResponse> findCurrent() {
        return ResponseEntity.ok(batchScheduleService.findCurrent());
    }

    @PutMapping
    @Operation(
        summary = "Update scheduler configuration",
        description = "Updates the batch scheduling strategy using CRON or FIXED_DELAY."
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Scheduler configuration updated successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid scheduler configuration"),
        @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<BatchScheduleResponse> update(@Valid @RequestBody final BatchScheduleRequest request) {
        return ResponseEntity.ok(batchScheduleService.update(request));
    }

    @DeleteMapping
    @Operation(
        summary = "Disable scheduler",
        description = "Disables automatic batch execution."
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Scheduler disabled successfully"),
        @ApiResponse(responseCode = "400", description = "Scheduler configuration is invalid or missing"),
        @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<BatchScheduleResponse> disable() {
        return ResponseEntity.ok(batchScheduleService.disable());
    }

    @PostMapping("/run-now")
    @Operation(
        summary = "Run batch immediately",
        description = "Triggers an immediate batch execution regardless of scheduler configuration."
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Batch executed successfully"),
        @ApiResponse(responseCode = "503", description = "Batch service is unavailable"),
        @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<BatchRunResponse> runNow() {
        return ResponseEntity.ok(batchService.run());
    }
}
