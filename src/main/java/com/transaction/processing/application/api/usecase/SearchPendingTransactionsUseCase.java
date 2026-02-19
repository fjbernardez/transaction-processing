package com.transaction.processing.application.api.usecase;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.transaction.processing.domain.model.Transaction;
import com.transaction.processing.domain.model.TransactionStatus;
import com.transaction.processing.domain.repository.TransactionRepositoryPort;

@Service
public class SearchPendingTransactionsUseCase {

    private final TransactionRepositoryPort transactionRepository;

    public SearchPendingTransactionsUseCase(TransactionRepositoryPort transactionRepository) {
        this.transactionRepository = transactionRepository;
    }

    // Delegates filtering/pagination to the repository to keep this use case query-focused.
    public Page<Transaction> execute(TransactionStatus status, Pageable pageable) {
        return transactionRepository.findByStatus(status, pageable);
    }
}
