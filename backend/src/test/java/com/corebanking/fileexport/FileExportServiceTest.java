package com.corebanking.fileexport;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.TestingAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import com.corebanking.accounts.Account;
import com.corebanking.accounts.AccountRepository;
import com.corebanking.auth.OwnershipService;
import com.corebanking.customers.Customer;
import com.corebanking.customers.CustomerRepository;
import com.corebanking.transactions.Transaction;
import com.corebanking.transactions.TransactionStatus;
import com.corebanking.transactions.TransactionType;

@ExtendWith(MockitoExtension.class)
class FileExportServiceTest {
    @Mock
    private AccountRepository accountRepository;

    @Mock
    private CustomerRepository customerRepository;

    @Mock
    private FileExportRepository fileExportRepository;

    @Mock
    private OwnershipService ownershipService;

    private FileExportService fileExportService;

    @BeforeEach
    void setUp() {
        fileExportService = new FileExportService(
                accountRepository,
                customerRepository,
                fileExportRepository,
                ownershipService);
    }

    @Test
    void statementSeparatesTransferDebitFeeAndBalance() {
        Instant transactionTime = Instant.parse("2026-06-01T10:00:00Z");
        Account source = Account.builder()
                .id(1L)
                .customerId(10L)
                .balance(new BigDecimal("898"))
                .build();
        Account destination = Account.builder()
                .id(2L)
                .customerId(20L)
                .balance(new BigDecimal("600"))
                .build();
        Transaction transaction = Transaction.builder()
                .id(100L)
                .sourceAccountId(1L)
                .destinationAccountId(2L)
                .amount(new BigDecimal("100"))
                .transactionFee(new BigDecimal("2"))
                .transactionType(TransactionType.TRANSFER)
                .transactionTime(transactionTime)
                .status(TransactionStatus.SUCCESS)
                .build();

        when(accountRepository.findById(1L)).thenReturn(Optional.of(source));
        when(accountRepository.findAllById(any())).thenReturn(List.of(source, destination));
        when(customerRepository.findById(10L)).thenReturn(Optional.of(Customer.builder()
                .id(10L)
                .name("Nguyen Van A")
                .build()));
        when(customerRepository.findAllById(any())).thenReturn(List.of(
                Customer.builder().id(10L).name("Nguyen Van A").build(),
                Customer.builder().id(20L).name("Le Van B").build()));
        when(fileExportRepository.findSuccessfulTransactionsForAccount(1L))
                .thenReturn(List.of(transaction));

        StatementExportData result = fileExportService.getStatement(
                new TestingAuthenticationToken(
                        "staff",
                        "password",
                        List.of(new SimpleGrantedAuthority("ROLE_STAFF"))),
                1L,
                LocalDate.of(2026, 6, 1),
                LocalDate.of(2026, 6, 1));

        StatementTransactionRow row = result.rows().get(0);
        assertThat(row.debit()).isEqualByComparingTo("100");
        assertThat(row.credit()).isEqualByComparingTo("0");
        assertThat(row.fee()).isEqualByComparingTo("2");
        assertThat(row.balance()).isEqualByComparingTo("898");
        assertThat(row.senderName()).isEqualTo("Nguyen Van A");
        assertThat(row.receiverName()).isEqualTo("Le Van B");
        assertThat(result.totalDebit()).isEqualByComparingTo("100");
        assertThat(result.totalFee()).isEqualByComparingTo("2");
    }

    @Test
    void statementCalculatesRunningBalanceWithCorrectDebitAndCreditDirection() {
        Instant creditTime = Instant.parse("2026-06-01T10:00:00Z");
        Instant debitTime = Instant.parse("2026-06-01T11:00:00Z");
        Account account = Account.builder()
                .id(1L)
                .customerId(10L)
                .balance(new BigDecimal("1050"))
                .build();
        Account otherAccount = Account.builder()
                .id(2L)
                .customerId(20L)
                .balance(new BigDecimal("0"))
                .build();
        Transaction debit = Transaction.builder()
                .id(2L)
                .sourceAccountId(1L)
                .destinationAccountId(2L)
                .amount(new BigDecimal("50"))
                .transactionFee(BigDecimal.ZERO)
                .transactionType(TransactionType.TRANSFER)
                .transactionTime(debitTime)
                .status(TransactionStatus.SUCCESS)
                .build();
        Transaction credit = Transaction.builder()
                .id(1L)
                .sourceAccountId(2L)
                .destinationAccountId(1L)
                .amount(new BigDecimal("100"))
                .transactionFee(BigDecimal.ZERO)
                .transactionType(TransactionType.TRANSFER)
                .transactionTime(creditTime)
                .status(TransactionStatus.SUCCESS)
                .build();

        when(accountRepository.findById(1L)).thenReturn(Optional.of(account));
        when(accountRepository.findAllById(any())).thenReturn(List.of(account, otherAccount));
        when(customerRepository.findById(10L)).thenReturn(Optional.of(Customer.builder()
                .id(10L)
                .name("Nguyen Van A")
                .build()));
        when(customerRepository.findAllById(any())).thenReturn(List.of(
                Customer.builder().id(10L).name("Nguyen Van A").build(),
                Customer.builder().id(20L).name("Le Van B").build()));
        when(fileExportRepository.findSuccessfulTransactionsForAccount(1L))
                .thenReturn(List.of(debit, credit));

        StatementExportData result = fileExportService.getStatement(
                new TestingAuthenticationToken(
                        "staff",
                        "password",
                        List.of(new SimpleGrantedAuthority("ROLE_STAFF"))),
                1L,
                LocalDate.of(2026, 6, 1),
                LocalDate.of(2026, 6, 1));

        assertThat(result.rows()).hasSize(2);
        assertThat(result.rows().get(0).credit()).isEqualByComparingTo("100");
        assertThat(result.rows().get(0).balance()).isEqualByComparingTo("1100");
        assertThat(result.rows().get(1).debit()).isEqualByComparingTo("50");
        assertThat(result.rows().get(1).balance()).isEqualByComparingTo("1050");
    }
}
