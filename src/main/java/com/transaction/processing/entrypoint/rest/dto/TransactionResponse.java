package com.transaction.processing.entrypoint.rest.dto;

import java.time.Instant;
import java.util.UUID;

import com.transaction.processing.domain.model.TransactionStatus;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Transaction response")
public record TransactionResponse(
        @Schema(description = "Transaction unique identifier", example = "2f0fd52c-f8a1-4f68-9e8b-4fdf1f36d67d")
        UUID id,
        @Schema(description = "Current transaction status", example = "PENDING")
        TransactionStatus status,
        @Schema(description = "Transaction creation timestamp in UTC", example = "2026-02-17T19:50:00Z")
        Instant createdAt,
        @Schema(description = "External reference informed by client", example = "ORDER-12345")
        String externalReference) {
}
