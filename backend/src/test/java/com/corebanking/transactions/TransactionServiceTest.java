package com.corebanking.transactions;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.lenient;

import com.corebanking.accounts.Account;
import com.corebanking.accounts.AccountRepository;
import com.corebanking.accounts.AccountStatus;
import com.corebanking.accounts.AccountTier;
import com.corebanking.auth.OwnershipService;
import com.corebanking.customers.Customer;
import com.corebanking.customers.CustomerRepository;
import com.corebanking.customers.CustomerType;
import com.corebanking.transactions.dtos.CreateDepositDto;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.core.Authentication;

@ExtendWith(MockitoExtension.class)
class TransactionServiceTest {
    @Mock private TransactionRepository transactionRepository;
    @Mock private AccountRepository accountRepository;
    @Mock private OwnershipService ownershipService;
    @Mock private TransactionLimitProperties transactionLimitProperties;
    @Mock private CustomerRepository customerRepository;
    @Mock private ApplicationEventPublisher eventPublisher;
    @Mock private Authentication authentication;

    @InjectMocks
    private TransactionService transactionService;

    @BeforeEach
    void setUpLimits() {
        lenient().when(transactionLimitProperties.forCustomerType(CustomerType.PERSONAL))
                .thenReturn(new TransactionLimitProperties.Limits(
                        new BigDecimal("100000000"),
                        new BigDecimal("500000000"),
                        20));
    }

    @Test
    void deposit_shouldIncreaseBalanceSaveTransactionAndPublishEvent() {
        Customer customer = Customer.builder()
                .id(8L)
                .customerType(CustomerType.PERSONAL)
                .build();
        Account account = Account.builder()
                .id(3L)
                .customerId(8L)
                .balance(new BigDecimal("1000000"))
                .status(AccountStatus.ACTIVE)
                .tier(AccountTier.BASIC)
                .build();
        when(transactionRepository.existsByIdempotencyKey("deposit-001")).thenReturn(false);
        when(ownershipService.getCurrentCustomer(authentication)).thenReturn(customer);
        when(accountRepository.findByIdAndCustomerId(3L, 8L)).thenReturn(Optional.of(account));
        when(accountRepository.findAllByCustomerId(8L)).thenReturn(List.of(account));
        when(transactionRepository.countSuccessfulForAccounts(any(), any(), any())).thenReturn(0L);
        when(transactionRepository.sumSuccessfulAmountForAccounts(any(), any(), any()))
                .thenReturn(BigDecimal.ZERO);
        when(accountRepository.save(account)).thenReturn(account);
        when(transactionRepository.save(any(Transaction.class))).thenAnswer(invocation -> {
            Transaction transaction = invocation.getArgument(0);
            transaction.setId(42L);
            return transaction;
        });

        var response = transactionService.deposit(
                authentication,
                CreateDepositDto.builder()
                        .idempotencyKey("deposit-001")
                        .accountId(3L)
                        .amount(new BigDecimal("500000"))
                        .build());

        assertThat(account.getBalance()).isEqualByComparingTo("1500000");
        assertThat(response.id()).isEqualTo(42L);
        assertThat(response.status()).isEqualTo(TransactionStatus.SUCCESS);
        verify(accountRepository).save(account);
        verify(eventPublisher).publishEvent(new TransactionCompletedEvent(42L));
    }

    @Test
    void deposit_shouldPersistFailedTransactionForRejectedAmount() {
        Customer customer = Customer.builder()
                .id(8L)
                .customerType(CustomerType.PERSONAL)
                .build();
        Account account = Account.builder()
                .id(3L)
                .customerId(8L)
                .balance(new BigDecimal("1000000"))
                .status(AccountStatus.ACTIVE)
                .tier(AccountTier.BASIC)
                .build();
        when(transactionRepository.existsByIdempotencyKey("deposit-002")).thenReturn(false);
        when(ownershipService.getCurrentCustomer(authentication)).thenReturn(customer);
        when(accountRepository.findByIdAndCustomerId(3L, 8L)).thenReturn(Optional.of(account));
        when(transactionRepository.save(any(Transaction.class))).thenAnswer(invocation -> invocation.getArgument(0));

        var response = transactionService.deposit(
                authentication,
                CreateDepositDto.builder()
                        .idempotencyKey("deposit-002")
                        .accountId(3L)
                        .amount(BigDecimal.ZERO)
                        .build());

        assertThat(response.status()).isEqualTo(TransactionStatus.FAIL);
        assertThat(response.failureReason()).isEqualTo("Transaction amount must be positive");
        assertThat(account.getBalance()).isEqualByComparingTo("1000000");
        verify(accountRepository, org.mockito.Mockito.never()).save(any(Account.class));
    }

    @Test
    void deposit_shouldRejectDuplicateIdempotencyKeyBeforeLoadingAccount() {
        when(transactionRepository.existsByIdempotencyKey("duplicate-key")).thenReturn(true);

        assertThatThrownBy(() -> transactionService.deposit(
                authentication,
                CreateDepositDto.builder()
                        .idempotencyKey("duplicate-key")
                        .accountId(3L)
                        .amount(new BigDecimal("100"))
                        .build()))
                .isInstanceOf(com.corebanking.shared.ConflictException.class)
                .hasMessage("Idempotency key has already been used: duplicate-key");
    }

    @Test
    void getCurrentTransaction_shouldRejectTransactionOutsideCustomerAccounts() {
        Customer customer = Customer.builder().id(8L).build();
        Transaction transaction = Transaction.builder()
                .id(42L)
                .sourceAccountId(99L)
                .destinationAccountId(100L)
                .build();
        Account ownedAccount = Account.builder().id(3L).customerId(8L).build();
        when(ownershipService.getCurrentCustomer(authentication)).thenReturn(customer);
        when(transactionRepository.findById(42L)).thenReturn(Optional.of(transaction));
        when(accountRepository.findAllByCustomerId(8L)).thenReturn(List.of(ownedAccount));

        assertThatThrownBy(() -> transactionService.getCurrentTransaction(authentication, 42L))
                .isInstanceOf(com.corebanking.shared.ForbiddenException.class)
                .hasMessage("Transaction does not belong to the current customer");
    }
}
