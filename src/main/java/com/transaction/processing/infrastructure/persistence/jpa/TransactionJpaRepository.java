package com.transaction.processing.infrastructure.persistence.jpa;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.transaction.processing.domain.model.TransactionStatus;
import com.transaction.processing.infrastructure.persistence.entity.TransactionEntity;

public interface TransactionJpaRepository extends JpaRepository<TransactionEntity, UUID> {

    Optional<TransactionEntity> findByIdempotencyKey(String idempotencyKey);

    Page<TransactionEntity> findByStatus(TransactionStatus status, Pageable pageable);
}
