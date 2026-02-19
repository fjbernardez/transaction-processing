package com.transaction.processing.domain.service;

import java.util.Optional;
import java.util.UUID;

public interface IdempotencyService {

    Optional<UUID> getCompletedTransactionId(String idempotencyKey);

    boolean markInProgress(String idempotencyKey);

    void markDone(String idempotencyKey, UUID transactionId);
}
