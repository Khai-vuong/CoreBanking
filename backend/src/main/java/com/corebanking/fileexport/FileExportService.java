package com.corebanking.fileexport;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.corebanking.accounts.Account;
import com.corebanking.accounts.AccountRepository;
import com.corebanking.auth.OwnershipService;
import com.corebanking.customers.Customer;
import com.corebanking.customers.CustomerRepository;
import com.corebanking.shared.ForbiddenException;
import com.corebanking.shared.ResourceNotFoundException;
import com.corebanking.transactions.Transaction;
import com.corebanking.transactions.TransactionType;

@Service
public class FileExportService {
    private static final BigDecimal ZERO = BigDecimal.ZERO;
    private static final ZoneOffset REPORT_ZONE = ZoneOffset.UTC;

    private final AccountRepository accountRepository;
    private final CustomerRepository customerRepository;
    private final FileExportRepository fileExportRepository;
    private final OwnershipService ownershipService;

    public FileExportService(
            AccountRepository accountRepository,
            CustomerRepository customerRepository,
            FileExportRepository fileExportRepository,
            OwnershipService ownershipService) {
        this.accountRepository = accountRepository;
        this.customerRepository = customerRepository;
        this.fileExportRepository = fileExportRepository;
        this.ownershipService = ownershipService;
    }

    @Transactional(readOnly = true)
    public StatementExportData getStatement(
            Authentication authentication,
            Long accountId,
            LocalDate fromDate,
            LocalDate toDate) {
        _validateDates(fromDate, toDate);
        _assertCanAccess(authentication, accountId);
        return generateStatement(accountId, fromDate, toDate);
    }

    public void assertCanAccess(Authentication authentication, Long accountId) {
        _assertCanAccess(authentication, accountId);
    }

    @Transactional(readOnly = true)
    public StatementExportData generateStatement(
            Long accountId,
            LocalDate fromDate,
            LocalDate toDate) {
        _validateDates(fromDate, toDate);
        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found: " + accountId));

        Customer accountCustomer = customerRepository.findById(account.getCustomerId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Customer not found: " + account.getCustomerId()));
        List<Transaction> history = fileExportRepository
                .findSuccessfulTransactionsForAccount(accountId);
        Map<Long, Account> accounts = _findAccounts(history);
        Map<Long, String> customerNames = _findCustomerNames(accounts);

        Instant fromTime = fromDate.atStartOfDay(REPORT_ZONE).toInstant();
        Instant toTimeExclusive = toDate.plusDays(1).atStartOfDay(REPORT_ZONE).toInstant();
        List<StatementTransactionRow> rows = _buildRows(
                history,
                accountId,
                customerNames,
                account.getBalance(),
                fromTime,
                toTimeExclusive);

        BigDecimal totalDebit = rows.stream()
                .map(StatementTransactionRow::debit)
                .reduce(ZERO, BigDecimal::add);
        BigDecimal totalCredit = rows.stream()
                .map(StatementTransactionRow::credit)
                .reduce(ZERO, BigDecimal::add);
        BigDecimal totalFee = rows.stream()
                .map(StatementTransactionRow::fee)
                .reduce(ZERO, BigDecimal::add);
        BigDecimal endingBalance = rows.isEmpty()
                ? account.getBalance()
                : rows.get(rows.size() - 1).balance();

        return new StatementExportData(
                account,
                accountCustomer.getName(),
                fromDate,
                toDate,
                rows,
                totalDebit,
                totalCredit,
                totalFee,
                endingBalance);
    }

    private void _assertCanAccess(Authentication authentication, Long accountId) {
        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found: " + accountId));
        boolean privileged = authentication.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_STAFF")
                        || authority.getAuthority().equals("ROLE_ADMIN"));
        if (!privileged && !ownershipService.ownsCustomer(authentication, account.getCustomerId())) {
            throw new ForbiddenException("You do not own this account");
        }
    }

    private void _validateDates(LocalDate fromDate, LocalDate toDate) {
        if (fromDate == null || toDate == null || fromDate.isAfter(toDate)) {
            throw new IllegalArgumentException("fromDate must be before or equal to toDate");
        }
    }

    private Map<Long, Account> _findAccounts(List<Transaction> history) {
        List<Long> accountIds = history.stream()
                .flatMap(transaction -> java.util.stream.Stream.of(
                        transaction.getSourceAccountId(),
                        transaction.getDestinationAccountId()))
                .filter(java.util.Objects::nonNull)
                .distinct()
                .toList();
        Map<Long, Account> accounts = new HashMap<>();
        accountRepository.findAllById(accountIds)
                .forEach(account -> accounts.put(account.getId(), account));
        return accounts;
    }

    private Map<Long, String> _findCustomerNames(Map<Long, Account> accounts) {
        List<Long> customerIds = accounts.values().stream()
                .map(Account::getCustomerId)
                .filter(java.util.Objects::nonNull)
                .distinct()
                .toList();
        Map<Long, String> names = new HashMap<>();
        customerRepository.findAllById(customerIds)
                .forEach(customer -> names.put(customer.getId(), customer.getName()));
        return accounts.values().stream()
                .collect(HashMap::new, (result, account) -> result.put(
                        account.getId(), names.getOrDefault(account.getCustomerId(), "Unknown")), HashMap::putAll);
    }

    private List<StatementTransactionRow> _buildRows(
            List<Transaction> history,
            Long accountId,
            Map<Long, String> customerNames,
            BigDecimal currentBalance,
            Instant fromTime,
            Instant toTimeExclusive) {
        BigDecimal balanceAfter = currentBalance == null ? ZERO : currentBalance;
        List<StatementTransactionRow> rows = new ArrayList<>();

        for (Transaction transaction : history) {
            BigDecimal impact = _impact(transaction, accountId);
            BigDecimal balanceBefore = balanceAfter.subtract(impact);
            if (!transaction.getTransactionTime().isBefore(fromTime)
                    && transaction.getTransactionTime().isBefore(toTimeExclusive)) {
                rows.add(_toRow(transaction, accountId, customerNames, balanceAfter));
            }
            balanceAfter = balanceBefore;
        }

        rows.sort(Comparator.comparing(StatementTransactionRow::transactionTime));
        return rows;
    }

    private BigDecimal _impact(Transaction transaction, Long accountId) {
        BigDecimal amount = transaction.getAmount() == null ? ZERO : transaction.getAmount();
        BigDecimal fee = transaction.getTransactionFee() == null
                ? ZERO
                : transaction.getTransactionFee();
        if (accountId.equals(transaction.getSourceAccountId())) {
            return amount.add(fee).negate();
        }
        if (accountId.equals(transaction.getDestinationAccountId())) {
            return amount;
        }
        return ZERO;
    }

    private StatementTransactionRow _toRow(
            Transaction transaction,
            Long accountId,
            Map<Long, String> customerNames,
            BigDecimal balance) {
        BigDecimal amount = transaction.getAmount() == null ? ZERO : transaction.getAmount();
        BigDecimal fee = transaction.getTransactionFee() == null
                ? ZERO
                : transaction.getTransactionFee();
        boolean debit = accountId.equals(transaction.getSourceAccountId());
        boolean credit = accountId.equals(transaction.getDestinationAccountId());
        String senderName = transaction.getSourceAccountId() == null
                ? null
                : customerNames.get(transaction.getSourceAccountId());
        String receiverName = transaction.getDestinationAccountId() == null
                ? null
                : customerNames.get(transaction.getDestinationAccountId());

        return new StatementTransactionRow(
                transaction.getTransactionTime(),
                debit ? amount : ZERO,
                credit ? amount : ZERO,
                fee,
                balance,
                transaction.getTransactionType(),
                senderName,
                receiverName);
    }
}
