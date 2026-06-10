package com.dataprocessing.api.controller;

import com.dataprocessing.api.dto.transaction.TransactionResponse;
import com.dataprocessing.api.dto.transaction.TransactionSummaryResponse;
import com.dataprocessing.api.service.TransactionService;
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
public class TransactionController {

    private final TransactionService transactionService;

    @GetMapping
    public ResponseEntity<List<TransactionResponse>> findAll() {
        return ResponseEntity.ok(transactionService.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<TransactionResponse> findById(@PathVariable final Long id) {
        return ResponseEntity.ok(transactionService.findById(id));
    }

    @GetMapping("/summary")
    public ResponseEntity<TransactionSummaryResponse> summary() {
        return ResponseEntity.ok(transactionService.summary());
    }
}
