package com.transaction.processing.infrastructure.redis;

import java.time.Duration;
import java.util.Optional;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.transaction.processing.domain.service.IdempotencyService;

@Service
public class RedisIdempotencyService implements IdempotencyService {

    private final IdempotencyRedisRepository idempotencyRedisRepository;
    private final Duration ttl;

    public RedisIdempotencyService(
            IdempotencyRedisRepository idempotencyRedisRepository,
            @Value("${app.idempotency.ttl-seconds:86400}") long ttlSeconds) {
        this.idempotencyRedisRepository = idempotencyRedisRepository;
        this.ttl = Duration.ofSeconds(ttlSeconds);
    }

    @Override
    public Optional<UUID> getCompletedTransactionId(String idempotencyKey) {
        // Only DONE keys are considered safe to return for retries.
        return idempotencyRedisRepository.findRecord(idempotencyKey)
                .filter(record -> record.status() == IdempotencyRedisRepository.Status.DONE)
                .map(IdempotencyRedisRepository.IdempotencyRecord::transactionId);
    }

    @Override
    public boolean markInProgress(String idempotencyKey) {
        // SETNX + TTL semantics in Redis: true means this request owns execution.
        return idempotencyRedisRepository.putInProgressIfAbsent(idempotencyKey, ttl);
    }

    @Override
    public void markDone(String idempotencyKey, UUID transactionId) {
        // DONE keeps the generated transaction id so future retries are deterministic.
        idempotencyRedisRepository.putDone(idempotencyKey, transactionId, ttl);
    }
}
