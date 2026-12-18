package com.corebanking.basicstatistics;

import com.corebanking.accounts.AccountRepository;
import com.corebanking.accounts.AccountTier;
import com.corebanking.basicstatistics.dtos.LocationStatisticResponse;
import com.corebanking.basicstatistics.dtos.TierStatisticResponse;
import com.corebanking.customers.CustomerRepository;
import com.corebanking.transactions.TransactionRepository;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import org.springframework.stereotype.Service;

@Service
public class BasicStatisticService {
    private static final String UNKNOWN_LOCATION = "UNKNOWN";

    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;
    private final CustomerRepository customerRepository;

    public BasicStatisticService(
            AccountRepository accountRepository,
            TransactionRepository transactionRepository,
            CustomerRepository customerRepository) {
        this.accountRepository = accountRepository;
        this.transactionRepository = transactionRepository;
        this.customerRepository = customerRepository;
    }

    public List<TierStatisticResponse> getAccountAndTransactionStatisticsByTier() {
        Map<AccountTier, Long> accountCounts = new EnumMap<>(AccountTier.class);
        Map<AccountTier, Long> transactionCounts = new EnumMap<>(AccountTier.class);

        for (AccountTier tier : AccountTier.values()) {
            accountCounts.put(tier, 0L);
            transactionCounts.put(tier, 0L);
        }

        // object[] row = {tier, count}
        for (Object[] row : accountRepository.countAccountsGroupedByTier()) {
            accountCounts.put((AccountTier) row[0], ((Number) row[1]).longValue());
        }

        for (Object[] row : transactionRepository.countTransactionsGroupedByTier()) {
            transactionCounts.put((AccountTier) row[0], ((Number) row[1]).longValue());
        }

        List<TierStatisticResponse> statistics = new ArrayList<>();
        for (AccountTier tier : AccountTier.values()) {
            statistics.add(TierStatisticResponse.builder()
                    .tier(tier)
                    .accountCount(accountCounts.get(tier))
                    .transactionCount(transactionCounts.get(tier))
                    .build());
        }

        return statistics;
    }

    public List<LocationStatisticResponse> getCustomerStatisticsByLocation() {
        Map<String, Long> customerCounts = new TreeMap<>();

        for (Object[] row : customerRepository.countCustomersGroupedByLocation()) {
            String location = _normalizeLocation((String) row[0]);
            long count = ((Number) row[1]).longValue();

            // Added merge because the location is normalized
            customerCounts.merge(location, count, Long::sum);
        }

        return customerCounts.entrySet().stream()
                .map(entry -> LocationStatisticResponse.builder()
                        .location(entry.getKey())
                        .customerCount(entry.getValue())
                        .build())
                .toList();
    }

    private String _normalizeLocation(String location) {
        if (location == null || location.isBlank()) {
            return UNKNOWN_LOCATION;
        }

        return location.trim();
    }
}
