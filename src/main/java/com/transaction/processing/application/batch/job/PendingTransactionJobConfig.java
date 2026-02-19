package com.transaction.processing.application.batch.job;

import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.transaction.processing.application.batch.listener.JobLoggingListener;

@Configuration
public class PendingTransactionJobConfig {

    @Bean
    public Job processPendingTransactionsJob(
            JobRepository jobRepository,
            Step processPendingTransactionsStep,
            JobLoggingListener jobLoggingListener) {
        return new JobBuilder("processPendingTransactionsJob", jobRepository)
                .listener(jobLoggingListener)
                .start(processPendingTransactionsStep)
                .build();
    }
}
