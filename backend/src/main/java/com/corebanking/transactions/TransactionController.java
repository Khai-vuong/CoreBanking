package com.corebanking.transactions;

import com.corebanking.transactions.dtos.CreateTransactionDto;
import com.corebanking.transactions.dtos.CreateDepositDto;
import com.corebanking.transactions.dtos.CreateTransferDto;
import com.corebanking.transactions.dtos.CreateWithdrawalDto;
import com.corebanking.transactions.dtos.TransactionResponse;
import com.corebanking.transactions.dtos.UpdateTransactionDto;
import java.math.BigDecimal;
import java.time.LocalDate;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/transactions")
@TransactionSwagger.Resource
public class TransactionController {
    private final TransactionService transactionService;

    public TransactionController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('STAFF', 'ADMIN')")
    @ResponseStatus(HttpStatus.CREATED)
    @TransactionSwagger.Create
    public TransactionResponse create(@Valid @RequestBody CreateTransactionDto dto) {
        return transactionService.create(dto);
    }

    @GetMapping("/me")
    @PreAuthorize("isAuthenticated()")
    @TransactionSwagger.CurrentList
    public Page<TransactionResponse> getCurrentTransactions(
            Authentication authentication,
            @PageableDefault(size = 20, sort = "id") Pageable pageable) {
        return transactionService.getCurrentTransactions(authentication, pageable);
    }

    @GetMapping("/me/{id}")
    @PreAuthorize("isAuthenticated()")
    @TransactionSwagger.CurrentGet
    public TransactionResponse getCurrentTransaction(
            Authentication authentication,
            @PathVariable Long id) {
        return transactionService.getCurrentTransaction(authentication, id);
    }

    @PostMapping("/me/deposit")
    @PreAuthorize("isAuthenticated()")
    @TransactionSwagger.Deposit
    public TransactionResponse deposit(
            Authentication authentication,
            @Valid @RequestBody CreateDepositDto dto) {
        return transactionService.deposit(authentication, dto);
    }

    @PostMapping("/me/withdraw")
    @PreAuthorize("isAuthenticated()")
    @TransactionSwagger.Withdraw
    public TransactionResponse withdraw(
            Authentication authentication,
            @Valid @RequestBody CreateWithdrawalDto dto) {
        return transactionService.withdraw(authentication, dto);
    }

    @PostMapping("/me/transfer")
    @PreAuthorize("isAuthenticated()")
    @TransactionSwagger.Transfer
    public TransactionResponse transfer(
            Authentication authentication,
            @Valid @RequestBody CreateTransferDto dto) {
        return transactionService.transfer(authentication, dto);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('STAFF', 'ADMIN')")
    @TransactionSwagger.GetById
    public TransactionResponse getById(@PathVariable Long id) {
        return transactionService.getById(id);
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('STAFF', 'ADMIN')")
    @TransactionSwagger.ListAll
    public Page<TransactionResponse> getBulk(
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate fromDate,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate toDate,
            @RequestParam(required = false) BigDecimal minAmount,
            @RequestParam(required = false) BigDecimal maxAmount,
            @RequestParam(required = false) TransactionType transactionType,
            @RequestParam(required = false) TransactionStatus status,
            @RequestParam(required = false) String transactionLocation,
            @RequestParam(required = false) String senderName,
            @RequestParam(required = false) String receiverName,
            @PageableDefault(size = 20, sort = "id") Pageable pageable) {
        TransactionFilter filter = new TransactionFilter(
                fromDate,
                toDate,
                minAmount,
                maxAmount,
                transactionType,
                status,
                transactionLocation,
                senderName,
                receiverName);

        return transactionService.getBulk(pageable, filter);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @TransactionSwagger.Update
    public TransactionResponse update(
            @PathVariable Long id,
            @Valid @RequestBody UpdateTransactionDto dto) {
        return transactionService.update(id, dto);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @TransactionSwagger.Delete
    public void delete(@PathVariable Long id) {
        transactionService.delete(id);
    }
}
