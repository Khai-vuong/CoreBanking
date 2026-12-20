package com.corebanking.accounts;

import com.corebanking.accounts.dtos.AccountResponse;
import com.corebanking.accounts.dtos.CreateAccountDto;
import com.corebanking.accounts.dtos.CreateOwnAccountDto;
import com.corebanking.accounts.dtos.UpdateAccountDto;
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
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/accounts")
@AccountSwagger.Resource
public class AccountController {
    private final AccountService accountService;

    public AccountController(AccountService accountService) {
        this.accountService = accountService;
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('STAFF', 'ADMIN')")
    @ResponseStatus(HttpStatus.CREATED)
    @AccountSwagger.Create
    public AccountResponse create(@Valid @RequestBody CreateAccountDto dto) {
        return accountService.create(dto);
    }

    @GetMapping("/me")
    @PreAuthorize("isAuthenticated()")
    @AccountSwagger.CurrentList
    public Page<AccountResponse> getCurrentAccounts(
            Authentication authentication,
            @PageableDefault(size = 20, sort = "id") Pageable pageable) {
        return accountService.getCurrentAccounts(authentication, pageable);
    }

    @GetMapping("/me/{id}")
    @PreAuthorize("isAuthenticated()")
    @AccountSwagger.CurrentGet
    public AccountResponse getCurrentAccount(
            Authentication authentication,
            @PathVariable Long id) {
        return accountService.getCurrentAccount(authentication, id);
    }

    @PostMapping("/me")
    @PreAuthorize("isAuthenticated()")
    @ResponseStatus(HttpStatus.CREATED)
    @AccountSwagger.CurrentCreate
    public AccountResponse createForCurrentCustomer(
            Authentication authentication,
            @Valid @RequestBody CreateOwnAccountDto dto) {
        return accountService.createForCurrentCustomer(authentication, dto);
    }

    @PatchMapping("/me/{id}/lock")
    @PreAuthorize("isAuthenticated()")
    @AccountSwagger.CurrentLock
    public AccountResponse lockCurrentAccount(
            Authentication authentication,
            @PathVariable Long id) {
        return accountService.lockCurrentAccount(authentication, id);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('STAFF', 'ADMIN')")
    @AccountSwagger.GetById
    public AccountResponse getById(@PathVariable Long id) {
        return accountService.getById(id);
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('STAFF', 'ADMIN')")
    @AccountSwagger.ListAll
    public Page<AccountResponse> getBulk(
            @PageableDefault(size = 20, sort = "id") Pageable pageable) {
        return accountService.getBulk(pageable);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('STAFF', 'ADMIN')")
    @AccountSwagger.Update
    public AccountResponse update(
            Authentication authentication,
            @PathVariable Long id,
            @Valid @RequestBody UpdateAccountDto dto) {
        return accountService.update(authentication, id, dto);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @AccountSwagger.Delete
    public void delete(@PathVariable Long id) {
        accountService.delete(id);
    }
}
