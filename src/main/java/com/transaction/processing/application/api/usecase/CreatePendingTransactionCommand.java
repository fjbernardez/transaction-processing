package com.transaction.processing.application.api.usecase;

import java.math.BigDecimal;

public record CreatePendingTransactionCommand(
        String externalReference,
        BigDecimal amount,
        String currency) {
}
