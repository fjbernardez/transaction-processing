package com.transaction.processing.infrastructure.persistence.adapter;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import com.transaction.processing.domain.model.Transaction;
import com.transaction.processing.domain.model.TransactionStatus;
import com.transaction.processing.domain.repository.TransactionRepositoryPort;
import com.transaction.processing.infrastructure.persistence.entity.TransactionEntity;
import com.transaction.processing.infrastructure.persistence.jpa.TransactionJpaRepository;

@Component
public class TransactionRepositoryAdapter implements TransactionRepositoryPort {

    private final TransactionJpaRepository transactionJpaRepository;

    public TransactionRepositoryAdapter(TransactionJpaRepository transactionJpaRepository) {
        this.transactionJpaRepository = transactionJpaRepository;
    }

    @Override
    public Transaction save(Transaction transaction) {
        // Persistence layer works with JPA entities; map back to domain to keep boundaries explicit.
        TransactionEntity saved = transactionJpaRepository.save(toEntity(transaction));
        return toDomain(saved);
    }

    @Override
    public Optional<Transaction> findById(UUID id) {
        return transactionJpaRepository.findById(id).map(this::toDomain);
    }

    @Override
    public Optional<Transaction> findByIdempotencyKey(String idempotencyKey) {
        return transactionJpaRepository.findByIdempotencyKey(idempotencyKey).map(this::toDomain);
    }

    @Override
    public Page<Transaction> findByStatus(TransactionStatus status, Pageable pageable) {
        return transactionJpaRepository.findByStatus(status, pageable).map(this::toDomain);
    }

    private TransactionEntity toEntity(Transaction transaction) {
        TransactionEntity entity = new TransactionEntity();
        entity.setId(transaction.getId());
        entity.setIdempotencyKey(transaction.getIdempotencyKey());
        entity.setExternalReference(transaction.getExternalReference());
        entity.setAmount(transaction.getAmount());
        entity.setCurrency(transaction.getCurrency());
        entity.setStatus(transaction.getStatus());
        entity.setCreatedAt(transaction.getCreatedAt());
        entity.setUpdatedAt(transaction.getUpdatedAt());
        entity.setProcessingAttempts(transaction.getProcessingAttempts());
        entity.setLastError(transaction.getLastError());
        return entity;
    }

    private Transaction toDomain(TransactionEntity entity) {
        // Domain object remains persistence-agnostic.
        return new Transaction(
                entity.getId(),
                entity.getIdempotencyKey(),
                entity.getExternalReference(),
                entity.getAmount(),
                entity.getCurrency(),
                entity.getStatus(),
                entity.getCreatedAt(),
                entity.getUpdatedAt(),
                entity.getProcessingAttempts(),
                entity.getLastError());
    }
}
