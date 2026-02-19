package com.transaction.processing.application.api.mapper;

import org.springframework.data.domain.Page;
import org.springframework.stereotype.Component;

import com.transaction.processing.domain.model.Transaction;
import com.transaction.processing.entrypoint.rest.dto.PageResponse;
import com.transaction.processing.entrypoint.rest.dto.TransactionResponse;

@Component
public class TransactionDtoMapper {

    public TransactionResponse toResponse(Transaction transaction) {
        // API response intentionally exposes a subset of domain fields.
        return new TransactionResponse(
                transaction.getId(),
                transaction.getStatus(),
                transaction.getCreatedAt(),
                transaction.getExternalReference());
    }

    public PageResponse<TransactionResponse> toPageResponse(Page<Transaction> transactions) {
        // Preserve Spring pagination metadata while mapping content item-by-item.
        return new PageResponse<>(
                transactions.map(this::toResponse).getContent(),
                transactions.getNumber(),
                transactions.getSize(),
                transactions.getTotalElements(),
                transactions.getTotalPages(),
                transactions.isFirst(),
                transactions.isLast());
    }
}
