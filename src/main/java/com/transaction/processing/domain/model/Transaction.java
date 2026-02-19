package com.transaction.processing.domain.model;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public class Transaction {

    private final UUID id;
    private final String idempotencyKey;
    private final String externalReference;
    private final BigDecimal amount;
    private final String currency;
    private final TransactionStatus status;
    private final Instant createdAt;
    private final Instant updatedAt;
    private final int processingAttempts;
    private final String lastError;

    public Transaction(
            UUID id,
            String idempotencyKey,
            String externalReference,
            BigDecimal amount,
            String currency,
            TransactionStatus status,
            Instant createdAt,
            Instant updatedAt,
            int processingAttempts,
            String lastError) {
        this.id = id;
        this.idempotencyKey = idempotencyKey;
        this.externalReference = externalReference;
        this.amount = amount;
        this.currency = currency;
        this.status = status;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.processingAttempts = processingAttempts;
        this.lastError = lastError;
    }

    public UUID getId() {
        return id;
    }

    public String getIdempotencyKey() {
        return idempotencyKey;
    }

    public String getExternalReference() {
        return externalReference;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public String getCurrency() {
        return currency;
    }

    public TransactionStatus getStatus() {
        return status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public int getProcessingAttempts() {
        return processingAttempts;
    }

    public String getLastError() {
        return lastError;
    }

    public Transaction withStatus(TransactionStatus newStatus, Instant newUpdatedAt) {
        return new Transaction(
                id,
                idempotencyKey,
                externalReference,
                amount,
                currency,
                newStatus,
                createdAt,
                newUpdatedAt,
                processingAttempts,
                lastError);
    }
}
