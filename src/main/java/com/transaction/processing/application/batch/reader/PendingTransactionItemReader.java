package com.transaction.processing.application.batch.reader;

import java.util.Collections;
import java.util.Iterator;

import org.springframework.batch.item.ItemReader;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

import com.transaction.processing.domain.model.Transaction;
import com.transaction.processing.domain.model.TransactionStatus;
import com.transaction.processing.domain.repository.TransactionRepositoryPort;

public class PendingTransactionItemReader implements ItemReader<Transaction> {

    private final TransactionRepositoryPort transactionRepository;
    private final int pageSize;
    private Iterator<Transaction> currentBatch = Collections.emptyIterator();

    public PendingTransactionItemReader(TransactionRepositoryPort transactionRepository, int pageSize) {
        this.transactionRepository = transactionRepository;
        this.pageSize = pageSize;
    }

    @Override
    public Transaction read() {
        if (!currentBatch.hasNext()) {
            // Load the oldest pending transactions to feed the next chunk.
            var page = transactionRepository.findByStatus(
                    TransactionStatus.PENDING,
                    PageRequest.of(0, pageSize, Sort.by(Sort.Direction.ASC, "createdAt")));

            if (page.isEmpty()) {
                return null;
            }

            currentBatch = page.getContent().iterator();
        }

        return currentBatch.next();
    }
}
