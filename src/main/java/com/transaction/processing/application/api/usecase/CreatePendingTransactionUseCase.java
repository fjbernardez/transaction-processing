package com.transaction.processing.application.api.usecase;

import java.time.Instant;
import java.util.Locale;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.transaction.processing.common.util.ClockProvider;
import com.transaction.processing.domain.model.Transaction;
import com.transaction.processing.domain.model.TransactionStatus;
import com.transaction.processing.domain.repository.TransactionRepositoryPort;
import com.transaction.processing.domain.service.IdempotencyService;

@Service
public class CreatePendingTransactionUseCase {

    private final TransactionRepositoryPort transactionRepository;
    private final IdempotencyService idempotencyService;
    private final ClockProvider clockProvider;

    public CreatePendingTransactionUseCase(
            TransactionRepositoryPort transactionRepository,
            IdempotencyService idempotencyService,
            ClockProvider clockProvider) {
        this.transactionRepository = transactionRepository;
        this.idempotencyService = idempotencyService;
        this.clockProvider = clockProvider;
    }

    @Transactional
    public Transaction execute(String idempotencyKey, CreatePendingTransactionCommand command) {
        // Fast path: if the key is already marked as DONE, return the persisted transaction.
        return idempotencyService.getCompletedTransactionId(idempotencyKey)
                .flatMap(transactionRepository::findById)
                .orElseGet(() -> createOrReuse(idempotencyKey, command));
    }

    private Transaction createOrReuse(String idempotencyKey, CreatePendingTransactionCommand command) {
        // The first request wins the "in-progress" marker. Others can only read existing state.
        if (!idempotencyService.markInProgress(idempotencyKey)) {
            return transactionRepository.findByIdempotencyKey(idempotencyKey)
                    .orElseThrow(() -> new IllegalArgumentException("Request with idempotency key is in progress"));
        }

        // If the record exists (e.g. created before writing DONE in Redis), reuse it and close idempotency state.
        return transactionRepository.findByIdempotencyKey(idempotencyKey)
                .map(existing -> {
                    idempotencyService.markDone(idempotencyKey, existing.getId());
                    return existing;
                })
                .orElseGet(() -> createNewTransaction(idempotencyKey, command));
    }

    private Transaction createNewTransaction(String idempotencyKey, CreatePendingTransactionCommand command) {
        Instant now = clockProvider.now();
        // New requests are always created as PENDING and normalized to upper-case currency.
        Transaction pendingTransaction = new Transaction(
                UUID.randomUUID(),
                idempotencyKey,
                command.externalReference(),
                command.amount(),
                command.currency().toUpperCase(Locale.ROOT),
                TransactionStatus.PENDING,
                now,
                now,
                0,
                null);

        Transaction persisted = transactionRepository.save(pendingTransaction);
        // Persisted id is stored so retries can return the exact same transaction.
        idempotencyService.markDone(idempotencyKey, persisted.getId());
        return persisted;
    }
}
