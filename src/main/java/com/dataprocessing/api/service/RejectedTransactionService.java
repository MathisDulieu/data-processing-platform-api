package com.dataprocessing.api.service;

import com.dataprocessing.api.dto.rejected.RejectedTransactionResponse;
import com.dataprocessing.api.exception.RejectedTransactionNotFoundException;
import com.dataprocessing.api.model.RejectedTransaction;
import com.dataprocessing.api.repository.RejectedTransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class RejectedTransactionService {

    private final RejectedTransactionRepository rejectedTransactionRepository;
    private final FileService fileService;

    public List<RejectedTransactionResponse> findAll() {
        return rejectedTransactionRepository.findAll()
            .stream()
            .map(this::toResponse)
            .toList();
    }

    public RejectedTransactionResponse findById(final Long id) {
        final RejectedTransaction rejectedTransaction = rejectedTransactionRepository.findById(id)
            .orElseThrow(() -> new RejectedTransactionNotFoundException(id));

        return this.toResponse(rejectedTransaction);
    }

    private RejectedTransactionResponse toResponse(final RejectedTransaction rejectedTransaction) {
        return RejectedTransactionResponse.builder()
            .id(rejectedTransaction.id())
            .importLogId(rejectedTransaction.importLogId())
            .reference(rejectedTransaction.reference())
            .field(rejectedTransaction.field())
            .reason(rejectedTransaction.reason())
            .rejectedAt(rejectedTransaction.rejectedAt())
            .build();
    }
}
