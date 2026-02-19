package com.transaction.processing.common.error;

import java.time.Instant;
import java.util.Map;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Standard API error response")
public record ApiError(
        @Schema(description = "Error timestamp in UTC", example = "2026-02-17T20:00:00Z")
        Instant timestamp,
        @Schema(description = "Application error code", example = "VALIDATION_ERROR")
        ErrorCodes code,
        @Schema(description = "Human readable message", example = "Validation failed")
        String message,
        @Schema(description = "Extra error details")
        Map<String, String> details) {
}
