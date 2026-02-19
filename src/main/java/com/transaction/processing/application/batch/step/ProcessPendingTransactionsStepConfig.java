package com.transaction.processing.application.batch.step;

import org.springframework.batch.core.Step;
import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.batch.item.ItemReader;
import org.springframework.batch.item.ItemWriter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.PlatformTransactionManager;

import com.transaction.processing.application.batch.processor.PendingTransactionProcessor;
import com.transaction.processing.application.batch.processor.PendingTransactionUpdate;
import com.transaction.processing.application.batch.reader.PendingTransactionItemReader;
import com.transaction.processing.application.batch.writer.PendingTransactionWriter;
import com.transaction.processing.common.util.ClockProvider;
import com.transaction.processing.domain.model.Transaction;
import com.transaction.processing.domain.repository.TransactionRepositoryPort;

@Configuration
public class ProcessPendingTransactionsStepConfig {

    @Bean
    @StepScope
    public ItemReader<Transaction> pendingTransactionReader(
            TransactionRepositoryPort transactionRepository,
            @Value("${app.batch.chunk-size:100}") int chunkSize) {
        return new PendingTransactionItemReader(transactionRepository, chunkSize);
    }

    @Bean
    public ItemProcessor<Transaction, PendingTransactionUpdate> pendingTransactionProcessor(
            ClockProvider clockProvider) {
        return new PendingTransactionProcessor(clockProvider);
    }

    @Bean
    public ItemWriter<PendingTransactionUpdate> pendingTransactionWriter(
            TransactionRepositoryPort transactionRepository) {
        return new PendingTransactionWriter(transactionRepository);
    }

    @Bean
    public Step processPendingTransactionsStep(
            JobRepository jobRepository,
            PlatformTransactionManager transactionManager,
            ItemReader<Transaction> pendingTransactionReader,
            ItemProcessor<Transaction, PendingTransactionUpdate> pendingTransactionProcessor,
            ItemWriter<PendingTransactionUpdate> pendingTransactionWriter,
            @Value("${app.batch.chunk-size:100}") int chunkSize) {

        return new StepBuilder("processPendingTransactionsStep", jobRepository)
                // The step keeps pulling chunks until the reader returns null.
                // Chunk size defines the commit boundary, not the total records processed per job run.
                .<Transaction, PendingTransactionUpdate>chunk(chunkSize, transactionManager)
                .reader(pendingTransactionReader)
                .processor(pendingTransactionProcessor)
                .writer(pendingTransactionWriter)
                .build();
    }
}
