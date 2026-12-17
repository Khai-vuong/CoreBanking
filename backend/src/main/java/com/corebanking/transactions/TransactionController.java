package com.corebanking.transactions;

import com.corebanking.transactions.dtos.CreateTransactionDto;
import com.corebanking.transactions.dtos.CreateDepositDto;
import com.corebanking.transactions.dtos.CreateTransferDto;
import com.corebanking.transactions.dtos.CreateWithdrawalDto;
import com.corebanking.transactions.dtos.TransactionResponse;
import com.corebanking.transactions.dtos.UpdateTransactionDto;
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
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/transactions")
public class TransactionController {
    private final TransactionService transactionService;

    public TransactionController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('STAFF', 'ADMIN')")
    @ResponseStatus(HttpStatus.CREATED)
    public TransactionResponse create(@Valid @RequestBody CreateTransactionDto dto) {
        return transactionService.create(dto);
    }

    @GetMapping("/me")
    @PreAuthorize("isAuthenticated()")
    public Page<TransactionResponse> getCurrentTransactions(
            Authentication authentication,
            @PageableDefault(size = 20, sort = "id") Pageable pageable) {
        return transactionService.getCurrentTransactions(authentication, pageable);
    }

    @GetMapping("/me/{id}")
    @PreAuthorize("isAuthenticated()")
    public TransactionResponse getCurrentTransaction(
            Authentication authentication,
            @PathVariable Long id) {
        return transactionService.getCurrentTransaction(authentication, id);
    }

    @PostMapping("/me/deposit")
    @PreAuthorize("isAuthenticated()")
    public TransactionResponse deposit(
            Authentication authentication,
            @Valid @RequestBody CreateDepositDto dto) {
        return transactionService.deposit(authentication, dto);
    }

    @PostMapping("/me/withdraw")
    @PreAuthorize("isAuthenticated()")
    public TransactionResponse withdraw(
            Authentication authentication,
            @Valid @RequestBody CreateWithdrawalDto dto) {
        return transactionService.withdraw(authentication, dto);
    }

    @PostMapping("/me/transfer")
    @PreAuthorize("isAuthenticated()")
    public TransactionResponse transfer(
            Authentication authentication,
            @Valid @RequestBody CreateTransferDto dto) {
        return transactionService.transfer(authentication, dto);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('STAFF', 'ADMIN')")
    public TransactionResponse getById(@PathVariable Long id) {
        return transactionService.getById(id);
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('STAFF', 'ADMIN')")
    public Page<TransactionResponse> getBulk(
            @PageableDefault(size = 20, sort = "id") Pageable pageable) {
        return transactionService.getBulk(pageable);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public TransactionResponse update(
            @PathVariable Long id,
            @Valid @RequestBody UpdateTransactionDto dto) {
        return transactionService.update(id, dto);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        transactionService.delete(id);
    }
}
