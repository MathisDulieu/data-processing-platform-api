package com.dataprocessing.api.controller;

import com.dataprocessing.api.dto.rejected.RejectedTransactionResponse;
import com.dataprocessing.api.dto.rejected.RetryRejectedTransactionRequest;
import com.dataprocessing.api.service.RejectedTransactionService;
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
public class RejectedTransactionController {

    private final RejectedTransactionService rejectedTransactionService;

    @GetMapping
    public ResponseEntity<List<RejectedTransactionResponse>> findAll() {
        return ResponseEntity.ok(rejectedTransactionService.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<RejectedTransactionResponse> findById(@PathVariable final Long id) {
        return ResponseEntity.ok(rejectedTransactionService.findById(id));
    }

    @PutMapping("/{id}/retry")
    public ResponseEntity<Void> retry(
        @PathVariable final Long id,
        @Valid @RequestBody final RetryRejectedTransactionRequest request
    ) {
        rejectedTransactionService.retry(id, request);
        return ResponseEntity.noContent().build();
    }
}
