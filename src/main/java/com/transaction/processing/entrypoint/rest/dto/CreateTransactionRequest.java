package com.transaction.processing.entrypoint.rest.dto;

import java.math.BigDecimal;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Schema(description = "Payload for creating a new transaction")
public class CreateTransactionRequest {

    @Schema(description = "External reference provided by the client", example = "ORDER-12345", maxLength = 255)
    @Size(max = 255)
    private String externalReference;

    @Schema(description = "Transaction amount", example = "150.75", minimum = "0.01")
    @NotNull
    @DecimalMin("0.01")
    private BigDecimal amount;

    @Schema(description = "ISO-4217 currency code", example = "USD", minLength = 3, maxLength = 3)
    @NotBlank
    @Size(min = 3, max = 3)
    private String currency;

    public String getExternalReference() {
        return externalReference;
    }

    public void setExternalReference(String externalReference) {
        this.externalReference = externalReference;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }
}
