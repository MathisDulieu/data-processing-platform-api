package com.dataprocessing.api.controller;

import com.dataprocessing.api.dto.rejected.RejectedTransactionResponse;
import com.dataprocessing.api.dto.rejected.RetryRejectedTransactionRequest;
import com.dataprocessing.api.service.RejectedTransactionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/rejected-transactions")
@Tag(
    name = "Rejected Transactions",
    description = "Rejected transaction inspection and retry operations"
)
public class RejectedTransactionController {

    private final RejectedTransactionService rejectedTransactionService;

    @GetMapping
    @Operation(
        summary = "List rejected transactions",
        description = "Returns all rejected transactions generated during batch executions."
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Rejected transactions retrieved successfully"),
        @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<List<RejectedTransactionResponse>> findAll() {
        return ResponseEntity.ok(rejectedTransactionService.findAll());
    }

    @GetMapping("/{id}")
    @Operation(
        summary = "Get rejected transaction",
        description = "Returns details about a rejected transaction."
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Rejected transaction retrieved successfully"),
        @ApiResponse(responseCode = "404", description = "Rejected transaction not found"),
        @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<RejectedTransactionResponse> findById(@PathVariable final Long id) {
        return ResponseEntity.ok(rejectedTransactionService.findById(id));
    }

    @PutMapping("/{id}/retry")
    @Operation(
        summary = "Retry rejected transaction",
        description = "Attempts to reprocess a rejected transaction after correction."
    )
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Rejected transaction marked for retry successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid retry request"),
        @ApiResponse(responseCode = "404", description = "Rejected transaction not found"),
        @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<Void> retry(
        @PathVariable final Long id,
        @Valid @RequestBody final RetryRejectedTransactionRequest request
    ) {
        rejectedTransactionService.retry(id, request);
        return ResponseEntity.noContent().build();
    }
}
