package com.transaction.processing.infrastructure.redis;

import java.time.Duration;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class IdempotencyRedisRepository {

    private static final String IN_PROGRESS = "IN_PROGRESS";
    private static final String DONE_PREFIX = "DONE:";

    private final StringRedisTemplate stringRedisTemplate;

    public IdempotencyRedisRepository(StringRedisTemplate stringRedisTemplate) {
        this.stringRedisTemplate = stringRedisTemplate;
    }

    public Optional<IdempotencyRecord> findRecord(String idempotencyKey) {
        String value = stringRedisTemplate.opsForValue().get(buildIdempotencyKey(idempotencyKey));
        if (value == null) {
            return Optional.empty();
        }

        if (IN_PROGRESS.equals(value)) {
            return Optional.of(new IdempotencyRecord(Status.IN_PROGRESS, null));
        }

        if (value.startsWith(DONE_PREFIX)) {
            UUID transactionId = UUID.fromString(value.substring(DONE_PREFIX.length()));
            return Optional.of(new IdempotencyRecord(Status.DONE, transactionId));
        }

        return Optional.empty();
    }

    public boolean putInProgressIfAbsent(String idempotencyKey, Duration ttl) {
        Boolean created = stringRedisTemplate.opsForValue().setIfAbsent(
                buildIdempotencyKey(idempotencyKey),
                IN_PROGRESS,
                ttl);
        return Boolean.TRUE.equals(created);
    }

    public void putDone(String idempotencyKey, UUID transactionId, Duration ttl) {
        stringRedisTemplate.opsForValue().set(buildIdempotencyKey(idempotencyKey), DONE_PREFIX + transactionId, ttl);
    }

    public boolean acquireLock(String lockName, Duration ttl) {
        Boolean lockCreated = stringRedisTemplate.opsForValue().setIfAbsent(buildLockKey(lockName), "1", ttl);
        return Boolean.TRUE.equals(lockCreated);
    }

    public void releaseLock(String lockName) {
        stringRedisTemplate.delete(buildLockKey(lockName));
    }

    private String buildIdempotencyKey(String idempotencyKey) {
        return "idem:txn:" + idempotencyKey;
    }

    private String buildLockKey(String lockName) {
        return "lock:batch:" + lockName;
    }

    public enum Status {
        IN_PROGRESS,
        DONE
    }

    public record IdempotencyRecord(Status status, UUID transactionId) {
    }
}
