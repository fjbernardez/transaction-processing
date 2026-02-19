package com.transaction.processing.application.batch.writer;

import org.springframework.batch.item.Chunk;
import org.springframework.batch.item.ItemWriter;

import com.transaction.processing.application.batch.processor.PendingTransactionUpdate;
import com.transaction.processing.domain.repository.TransactionRepositoryPort;

public class PendingTransactionWriter implements ItemWriter<PendingTransactionUpdate> {

    private final TransactionRepositoryPort transactionRepository;

    public PendingTransactionWriter(TransactionRepositoryPort transactionRepository) {
        this.transactionRepository = transactionRepository;
    }

    @Override
    public void write(Chunk<? extends PendingTransactionUpdate> items) {
        // Writes both status transitions inside the chunk transaction.
        for (PendingTransactionUpdate update : items) {
            transactionRepository.save(update.processing());
            transactionRepository.save(update.processed());
        }
    }
}
