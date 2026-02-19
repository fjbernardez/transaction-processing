package com.transaction.processing.application.batch.processor;

import java.time.Instant;

import org.springframework.batch.item.ItemProcessor;

import com.transaction.processing.common.util.ClockProvider;
import com.transaction.processing.domain.model.Transaction;
import com.transaction.processing.domain.model.TransactionStatus;

public class PendingTransactionProcessor implements ItemProcessor<Transaction, PendingTransactionUpdate> {

    private final ClockProvider clockProvider;

    public PendingTransactionProcessor(ClockProvider clockProvider) {
        this.clockProvider = clockProvider;
    }

    @Override
    public PendingTransactionUpdate process(Transaction transaction) {
        Instant processingTime = clockProvider.now();
        Transaction processing = transaction.withStatus(TransactionStatus.PROCESSING, processingTime);

        Instant processedTime = clockProvider.now();
        Transaction processed = processing.withStatus(TransactionStatus.PROCESSED, processedTime);

        return new PendingTransactionUpdate(processing, processed);
    }
}
