package com.dataprocessing.api.controller;

import com.dataprocessing.api.dto.transaction.TransactionResponse;
import com.dataprocessing.api.dto.transaction.TransactionSummaryResponse;
import com.dataprocessing.api.service.TransactionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/transactions")
@Tag(
    name = "Transactions",
    description = "Processed transaction operations"
)
public class TransactionController {

    private final TransactionService transactionService;

    @GetMapping
    @Operation(
        summary = "List transactions",
        description = "Returns all processed transactions."
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Transactions retrieved successfully"),
        @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<List<TransactionResponse>> findAll() {
        return ResponseEntity.ok(transactionService.findAll());
    }

    @GetMapping("/{id}")
    @Operation(
        summary = "Get transaction",
        description = "Returns a processed transaction by identifier."
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Transaction retrieved successfully"),
        @ApiResponse(responseCode = "404", description = "Transaction not found"),
        @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<TransactionResponse> findById(@PathVariable final Long id) {
        return ResponseEntity.ok(transactionService.findById(id));
    }

    @GetMapping("/summary")
    @Operation(
        summary = "Get transaction summary",
        description = "Returns aggregated transaction statistics used by dashboards."
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Transaction summary retrieved successfully"),
        @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<TransactionSummaryResponse> summary() {
        return ResponseEntity.ok(transactionService.summary());
    }
}
