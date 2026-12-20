package com.corebanking.accounts;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.corebanking.accountstatushistory.AccountStatusHistoryService;
import com.corebanking.auth.OwnershipService;
import com.corebanking.accounts.dtos.CreateAccountDto;
import com.corebanking.accounts.dtos.CreateOwnAccountDto;
import com.corebanking.accounts.dtos.UpdateAccountDto;
import com.corebanking.customers.Customer;
import com.corebanking.shared.ForbiddenException;
import com.corebanking.shared.ResourceNotFoundException;
import com.corebanking.users.User;
import java.math.BigDecimal;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.Authentication;

@ExtendWith(MockitoExtension.class)
class AccountServiceTest {
    @Mock private AccountRepository accountRepository;
    @Mock private OwnershipService ownershipService;
    @Mock private AccountStatusHistoryService statusHistoryService;
    @Mock private Authentication authentication;

    @InjectMocks
    private AccountService accountService;

    @Test
    void create_shouldApplyBalanceAndCalculateTier() {
        CreateAccountDto dto = CreateAccountDto.builder()
                .customerId(8L)
                .balance(new BigDecimal("100000000"))
                .transactionLimit(new BigDecimal("50000000"))
                .build();
        when(accountRepository.save(any(Account.class))).thenAnswer(invocation -> {
            Account account = invocation.getArgument(0);
            account.setId(3L);
            return account;
        });

        var response = accountService.create(dto);

        assertThat(response.id()).isEqualTo(3L);
        assertThat(response.balance()).isEqualByComparingTo("100000000");
        assertThat(response.status()).isEqualTo(AccountStatus.ACTIVE);
        assertThat(response.tier()).isEqualTo(AccountTier.GOLD);
    }

    @Test
    void getById_shouldRejectUnknownAccount() {
        when(accountRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> accountService.getById(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Account not found: 99");
    }

    @Test
    void getCurrentAccount_shouldRejectAccountOwnedByAnotherCustomer() {
        Customer customer = Customer.builder().id(8L).build();
        when(ownershipService.getCurrentCustomer(authentication)).thenReturn(customer);
        when(accountRepository.findByIdAndCustomerId(3L, 8L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> accountService.getCurrentAccount(authentication, 3L))
                .isInstanceOf(ForbiddenException.class)
                .hasMessage("Account does not belong to the current customer");
    }

    @Test
    void lockCurrentAccount_shouldRecordStatusHistory() {
        Customer customer = Customer.builder().id(8L).build();
        User user = User.builder().id(20L).build();
        Account account = Account.builder()
                .id(3L)
                .customerId(8L)
                .status(AccountStatus.ACTIVE)
                .tier(AccountTier.BASIC)
                .balance(BigDecimal.ZERO)
                .build();
        when(ownershipService.getCurrentCustomer(authentication)).thenReturn(customer);
        when(ownershipService.getCurrentUser(authentication)).thenReturn(user);
        when(accountRepository.findByIdAndCustomerId(3L, 8L)).thenReturn(Optional.of(account));
        when(accountRepository.save(account)).thenReturn(account);

        var response = accountService.lockCurrentAccount(authentication, 3L);

        assertThat(response.status()).isEqualTo(AccountStatus.LOCKED);
        verify(statusHistoryService).recordStatusChange(
                account,
                AccountStatus.ACTIVE,
                AccountStatus.LOCKED,
                "Locked by account owner",
                user);
    }

    @Test
    void lockCurrentAccount_shouldRejectClosedAccount() {
        Account account = Account.builder().id(3L).status(AccountStatus.CLOSED).build();
        when(ownershipService.getCurrentCustomer(authentication))
                .thenReturn(Customer.builder().id(8L).build());
        when(accountRepository.findByIdAndCustomerId(3L, 8L)).thenReturn(Optional.of(account));

        assertThatThrownBy(() -> accountService.lockCurrentAccount(authentication, 3L))
                .isInstanceOf(ForbiddenException.class)
                .hasMessage("A closed account cannot be locked");
    }

    @Test
    void update_shouldRecordStatusChangeWhenStatusChanges() {
        Account account = Account.builder()
                .id(3L)
                .customerId(8L)
                .status(AccountStatus.ACTIVE)
                .tier(AccountTier.BASIC)
                .balance(BigDecimal.ZERO)
                .build();
        User user = User.builder().id(20L).build();
        when(accountRepository.findById(3L)).thenReturn(Optional.of(account));
        when(accountRepository.save(account)).thenReturn(account);
        when(ownershipService.getCurrentUser(authentication)).thenReturn(user);

        var response = accountService.update(
                authentication,
                3L,
                UpdateAccountDto.builder()
                        .status(AccountStatus.LOCKED)
                        .reason("Compliance review")
                        .build());

        assertThat(response.status()).isEqualTo(AccountStatus.LOCKED);
        verify(statusHistoryService).recordStatusChange(
                account,
                AccountStatus.ACTIVE,
                AccountStatus.LOCKED,
                "Compliance review",
                user);
    }

    @Test
    void createForCurrentCustomer_shouldCreatePendingZeroBalanceAccount() {
        Customer customer = Customer.builder().id(8L).build();
        when(ownershipService.getCurrentCustomer(authentication)).thenReturn(customer);
        when(accountRepository.save(any(Account.class))).thenAnswer(invocation -> {
            Account account = invocation.getArgument(0);
            account.setId(4L);
            return account;
        });

        var response = accountService.createForCurrentCustomer(
                authentication,
                CreateOwnAccountDto.builder()
                        .transactionLimit(new BigDecimal("50000000"))
                        .build());

        assertThat(response.id()).isEqualTo(4L);
        assertThat(response.customerId()).isEqualTo(8L);
        assertThat(response.balance()).isEqualByComparingTo(BigDecimal.ZERO);
        assertThat(response.status()).isEqualTo(AccountStatus.PENDING);
        assertThat(response.tier()).isEqualTo(AccountTier.BASIC);
    }

    @Test
    void update_shouldChangeTransactionLimitWithoutStatusHistory() {
        Account account = Account.builder()
                .id(3L)
                .customerId(8L)
                .status(AccountStatus.ACTIVE)
                .transactionLimit(new BigDecimal("10000000"))
                .balance(BigDecimal.ZERO)
                .tier(AccountTier.BASIC)
                .build();
        when(accountRepository.findById(3L)).thenReturn(Optional.of(account));
        when(accountRepository.save(account)).thenReturn(account);

        var response = accountService.update(
                authentication,
                3L,
                UpdateAccountDto.builder()
                        .transactionLimit(new BigDecimal("50000000"))
                        .build());

        assertThat(response.transactionLimit()).isEqualByComparingTo("50000000");
        org.mockito.Mockito.verifyNoInteractions(statusHistoryService);
    }

    @Test
    void lockCurrentAccount_shouldNotCreateHistoryWhenAlreadyLocked() {
        Account account = Account.builder()
                .id(3L)
                .customerId(8L)
                .status(AccountStatus.LOCKED)
                .balance(BigDecimal.ZERO)
                .tier(AccountTier.BASIC)
                .build();
        when(ownershipService.getCurrentCustomer(authentication))
                .thenReturn(Customer.builder().id(8L).build());
        when(accountRepository.findByIdAndCustomerId(3L, 8L)).thenReturn(Optional.of(account));

        var response = accountService.lockCurrentAccount(authentication, 3L);

        assertThat(response.status()).isEqualTo(AccountStatus.LOCKED);
        org.mockito.Mockito.verifyNoInteractions(statusHistoryService);
        org.mockito.Mockito.verify(accountRepository, org.mockito.Mockito.never()).save(any(Account.class));
    }
}
