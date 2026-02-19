package com.transaction.processing.entrypoint.rest.controller;

import java.time.Instant;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.JobExecution;
import org.springframework.batch.core.JobParameters;
import org.springframework.batch.core.JobParametersBuilder;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.batch.core.JobParametersInvalidException;
import org.springframework.batch.core.repository.JobExecutionAlreadyRunningException;
import org.springframework.batch.core.repository.JobInstanceAlreadyCompleteException;
import org.springframework.batch.core.repository.JobRestartException;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.transaction.processing.common.error.ApiError;
import com.transaction.processing.entrypoint.rest.dto.BatchJobLaunchResponse;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/batch")
@Tag(name = "Batch", description = "Operations for batch jobs")
public class BatchJobController {

    private static final Logger log = LoggerFactory.getLogger(BatchJobController.class);

    private final JobLauncher jobLauncher;
    private final Job processPendingTransactionsJob;

    public BatchJobController(
            @Qualifier("batchJobLauncher") JobLauncher jobLauncher,
            @Qualifier("processPendingTransactionsJob") Job processPendingTransactionsJob) {
        this.jobLauncher = jobLauncher;
        this.processPendingTransactionsJob = processPendingTransactionsJob;
    }

    @PostMapping("/transactions/process-pending")
    @Operation(
            summary = "Process pending transactions",
            description = "Triggers the pending transactions batch job asynchronously")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "202", description = "Job accepted"),
            @ApiResponse(responseCode = "400", description = "Invalid job execution request",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    public ResponseEntity<BatchJobLaunchResponse> processPendingTransactions() {
        JobParameters parameters = new JobParametersBuilder()
                .addLong("startedAt", System.currentTimeMillis())
                .toJobParameters();

        try {
            JobExecution execution = jobLauncher.run(processPendingTransactionsJob, parameters);
            return ResponseEntity.accepted().body(new BatchJobLaunchResponse(
                    processPendingTransactionsJob.getName(),
                    execution.getId(),
                    execution.getStatus().name(),
                    Instant.now()));
        } catch (JobExecutionAlreadyRunningException
                | JobRestartException
                | JobInstanceAlreadyCompleteException
                | JobParametersInvalidException ex) {
            log.warn("Unable to start batch job {}", processPendingTransactionsJob.getName(), ex);
            throw new IllegalArgumentException("Unable to start batch job: " + ex.getMessage());
        }
    }
}
