package com.corebanking.transactions;

import com.corebanking.transactions.dtos.CreateDepositDto;
import com.corebanking.transactions.dtos.CreateTransactionDto;
import com.corebanking.transactions.dtos.CreateTransferDto;
import com.corebanking.transactions.dtos.CreateWithdrawalDto;
import com.corebanking.transactions.dtos.TransactionResponse;
import com.corebanking.transactions.dtos.UpdateTransactionDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

public final class TransactionSwagger {
    private TransactionSwagger() {
    }

    @Target(ElementType.TYPE)
    @Retention(RetentionPolicy.RUNTIME)
    @Tag(name = "Transactions", description = "Deposits, withdrawals, transfers and transaction lookup")
    @SecurityRequirement(name = "bearerAuth")
    public @interface Resource {
    }

    @Target(ElementType.METHOD)
    @Retention(RetentionPolicy.RUNTIME)
    @Operation(summary = "Create a transaction", description = "Creates a transaction for STAFF or ADMIN. Use the specialized /me endpoints for customer-owned operations.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Transaction created", content = @Content(schema = @Schema(implementation = TransactionResponse.class))),
            @ApiResponse(responseCode = "400", description = "Invalid transaction request"),
            @ApiResponse(responseCode = "409", description = "Idempotency key already used")
    })
    @io.swagger.v3.oas.annotations.parameters.RequestBody(required = true, content = @Content(schema = @Schema(implementation = CreateTransactionDto.class), examples = @ExampleObject(name = "Transfer", value = """
            {
              "idempotencyKey": "swagger-transfer-001",
              "transactionType": "TRANSFER",
              "sourceAccountId": 1,
              "destinationAccountId": 3,
              "amount": 100000,
              "transactionFee": 0,
              "transactionLocation": "Swagger UI"
            }
            """)))
    public @interface Create {
    }

    @Target(ElementType.METHOD)
    @Retention(RetentionPolicy.RUNTIME)
    @Operation(summary = "List my transactions", description = "Returns paginated transactions involving accounts owned by the authenticated customer.")
    @ApiResponse(responseCode = "200", description = "Transactions returned")
    @Parameters({
            @Parameter(name = "page", description = "Zero-based page index.", example = "0"),
            @Parameter(name = "size", description = "Number of records per page.", example = "10"),
            @Parameter(name = "sort", description = "Sort expression in field,direction format, for example createdAt,desc.", example = "createdAt,desc")
    })
    public @interface CurrentList {
    }

    @Target(ElementType.METHOD)
    @Retention(RetentionPolicy.RUNTIME)
    @Operation(summary = "Get my transaction", description = "Returns a transaction owned by or involving the authenticated customer.")
    @ApiResponse(responseCode = "200", description = "Transaction returned", content = @Content(schema = @Schema(implementation = TransactionResponse.class)))
    public @interface CurrentGet {
    }

    @Target(ElementType.METHOD)
    @Retention(RetentionPolicy.RUNTIME)
    @Operation(summary = "Deposit to my account", description = "Creates a deposit transaction for one of the authenticated customer's accounts.")
    @ApiResponse(responseCode = "201", description = "Deposit created", content = @Content(schema = @Schema(implementation = TransactionResponse.class)))
    @io.swagger.v3.oas.annotations.parameters.RequestBody(required = true, content = @Content(schema = @Schema(implementation = CreateDepositDto.class), examples = @ExampleObject(name = "Deposit", value = """
            {
              "idempotencyKey": "swagger-deposit-001",
              "accountId": 1,
              "amount": 500000,
              "transactionFee": 0,
              "transactionLocation": "Swagger UI"
            }
            """)))
    public @interface Deposit {
    }

    @Target(ElementType.METHOD)
    @Retention(RetentionPolicy.RUNTIME)
    @Operation(summary = "Withdraw from my account", description = "Creates a withdrawal from one of the authenticated customer's accounts.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Withdrawal created", content = @Content(schema = @Schema(implementation = TransactionResponse.class))),
            @ApiResponse(responseCode = "400", description = "Invalid amount or insufficient balance")
    })
    @io.swagger.v3.oas.annotations.parameters.RequestBody(required = true, content = @Content(schema = @Schema(implementation = CreateWithdrawalDto.class), examples = @ExampleObject(name = "Withdrawal", value = """
            {
              "idempotencyKey": "swagger-withdrawal-001",
              "accountId": 1,
              "amount": 100000,
              "transactionFee": 0,
              "transactionLocation": "Swagger UI"
            }
            """)))
    public @interface Withdraw {
    }

    @Target(ElementType.METHOD)
    @Retention(RetentionPolicy.RUNTIME)
    @Operation(summary = "Transfer from my account", description = "Transfers money between accounts, subject to ownership, balance, tier and transaction-limit rules.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Transfer created", content = @Content(schema = @Schema(implementation = TransactionResponse.class))),
            @ApiResponse(responseCode = "400", description = "Invalid transfer or insufficient balance"),
            @ApiResponse(responseCode = "409", description = "Idempotency key already used")
    })
    @io.swagger.v3.oas.annotations.parameters.RequestBody(required = true, content = @Content(schema = @Schema(implementation = CreateTransferDto.class), examples = @ExampleObject(name = "Transfer", value = """
            {
              "idempotencyKey": "swagger-transfer-me-001",
              "sourceAccountId": 1,
              "destinationAccountId": 3,
              "amount": 100000,
              "transactionFee": 0,
              "transactionLocation": "Swagger UI"
            }
            """)))
    public @interface Transfer {
    }

    @Target(ElementType.METHOD)
    @Retention(RetentionPolicy.RUNTIME)
    @Operation(summary = "Get transaction by ID", description = "Returns a transaction by ID for STAFF or ADMIN.")
    @ApiResponse(responseCode = "200", description = "Transaction returned", content = @Content(schema = @Schema(implementation = TransactionResponse.class)))
    public @interface GetById {
    }

    @Target(ElementType.METHOD)
    @Retention(RetentionPolicy.RUNTIME)
    @Operation(summary = "Search transactions", description = "Returns paginated transactions filtered by date, amount, type, status, location or sender/receiver name.")
    @ApiResponse(responseCode = "200", description = "Filtered transactions returned")
    @Parameters({
            @Parameter(name = "page", description = "Zero-based page index.", example = "0"),
            @Parameter(name = "size", description = "Number of records per page.", example = "10"),
            @Parameter(name = "sort", description = "Sort expression in field,direction format, for example createdAt,desc.", example = "createdAt,desc"),
            @Parameter(name = "fromDate", description = "Inclusive start date (yyyy-MM-dd).", example = "2026-12-01"),
            @Parameter(name = "toDate", description = "Inclusive end date (yyyy-MM-dd).", example = "2026-12-31")
    })
    public @interface ListAll {
    }

    @Target(ElementType.METHOD)
    @Retention(RetentionPolicy.RUNTIME)
    @Operation(summary = "Update a transaction", description = "Updates mutable transaction metadata. Restricted to ADMIN.")
    @ApiResponse(responseCode = "200", description = "Transaction updated", content = @Content(schema = @Schema(implementation = TransactionResponse.class)))
    @io.swagger.v3.oas.annotations.parameters.RequestBody(required = true, content = @Content(schema = @Schema(implementation = UpdateTransactionDto.class), examples = @ExampleObject(name = "Update transaction", value = """
            {
              "transactionFee": 1000,
              "transactionLocation": "Reviewed by operations"
            }
            """)))
    public @interface Update {
    }

    @Target(ElementType.METHOD)
    @Retention(RetentionPolicy.RUNTIME)
    @Operation(summary = "Delete a transaction", description = "Permanently deletes a transaction. Restricted to ADMIN.")
    @ApiResponse(responseCode = "204", description = "Transaction deleted")
    public @interface Delete {
    }
}
