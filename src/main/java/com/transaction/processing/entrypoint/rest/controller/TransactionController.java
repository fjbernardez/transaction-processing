package com.transaction.processing.entrypoint.rest.controller;

import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.transaction.processing.application.api.mapper.TransactionDtoMapper;
import com.transaction.processing.application.api.usecase.CreatePendingTransactionCommand;
import com.transaction.processing.application.api.usecase.CreatePendingTransactionUseCase;
import com.transaction.processing.application.api.usecase.SearchPendingTransactionsUseCase;
import com.transaction.processing.domain.model.Transaction;
import com.transaction.processing.domain.model.TransactionStatus;
import com.transaction.processing.entrypoint.rest.dto.CreateTransactionRequest;
import com.transaction.processing.entrypoint.rest.dto.PageResponse;
import com.transaction.processing.entrypoint.rest.dto.TransactionResponse;
import com.transaction.processing.common.error.ApiError;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springdoc.core.annotations.ParameterObject;

@RestController
@RequestMapping("/transactions")
@Tag(name = "Transactions", description = "Operations for creating and querying transactions")
public class TransactionController {

    private final CreatePendingTransactionUseCase createPendingTransactionUseCase;
    private final SearchPendingTransactionsUseCase searchPendingTransactionsUseCase;
    private final TransactionDtoMapper transactionDtoMapper;

    public TransactionController(
            CreatePendingTransactionUseCase createPendingTransactionUseCase,
            SearchPendingTransactionsUseCase searchPendingTransactionsUseCase,
            TransactionDtoMapper transactionDtoMapper) {
        this.createPendingTransactionUseCase = createPendingTransactionUseCase;
        this.searchPendingTransactionsUseCase = searchPendingTransactionsUseCase;
        this.transactionDtoMapper = transactionDtoMapper;
    }

    @PostMapping
    @Operation(
            summary = "Create transaction",
            description = "Creates a pending transaction using an idempotency key")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Transaction created"),
            @ApiResponse(responseCode = "400", description = "Validation or bad request error",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    public ResponseEntity<TransactionResponse> createTransaction(
            @Parameter(
                    in = ParameterIn.HEADER,
                    name = "Idempotency-Key",
                    description = "Unique key to safely retry transaction creation",
                    required = true,
                    example = "6f6d65-idempotency-key-123")
            @RequestHeader("Idempotency-Key") String idempotencyKey,
            @Valid @RequestBody CreateTransactionRequest request) {
        CreatePendingTransactionCommand command = new CreatePendingTransactionCommand(
                request.getExternalReference(),
                request.getAmount(),
                request.getCurrency());
        Transaction transaction = createPendingTransactionUseCase.execute(idempotencyKey, command);
        return ResponseEntity.status(HttpStatus.CREATED).body(transactionDtoMapper.toResponse(transaction));
    }

    @GetMapping
    @Operation(summary = "List transactions", description = "Returns a paginated list of transactions by status")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Transactions found"),
            @ApiResponse(responseCode = "400", description = "Invalid status or pagination parameters",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    public PageResponse<TransactionResponse> getTransactions(
            @Parameter(description = "Filter transactions by status", example = "PENDING")
            @RequestParam(defaultValue = "PENDING") TransactionStatus status,
            @ParameterObject @PageableDefault(size = 20, sort = "createdAt") Pageable pageable) {
        return transactionDtoMapper.toPageResponse(searchPendingTransactionsUseCase.execute(status, pageable));
    }
}
