package com.transaction.processing.domain.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.transaction.processing.domain.model.Transaction;
import com.transaction.processing.domain.model.TransactionStatus;

public interface TransactionRepositoryPort {

    Transaction save(Transaction transaction);

    Optional<Transaction> findById(UUID id);

    Optional<Transaction> findByIdempotencyKey(String idempotencyKey);

    Page<Transaction> findByStatus(TransactionStatus status, Pageable pageable);
}
