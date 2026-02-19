package com.transaction.processing.application.batch.processor;

import com.transaction.processing.domain.model.Transaction;

public record PendingTransactionUpdate(Transaction processing, Transaction processed) {
}
