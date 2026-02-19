package com.transaction.processing.entrypoint.rest.dto;

import java.time.Instant;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Batch job launch response")
public record BatchJobLaunchResponse(
        @Schema(description = "Batch job name", example = "processPendingTransactionsJob")
        String jobName,
        @Schema(description = "Job execution identifier", example = "42")
        Long executionId,
        @Schema(description = "Execution status after launch", example = "STARTED")
        String status,
        @Schema(description = "Request acceptance timestamp in UTC", example = "2026-02-17T21:00:00Z")
        Instant acceptedAt) {
}
