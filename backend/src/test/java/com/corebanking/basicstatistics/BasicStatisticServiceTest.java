package com.corebanking.basicstatistics;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import com.corebanking.accounts.AccountRepository;
import com.corebanking.accounts.AccountTier;
import com.corebanking.customers.CustomerRepository;
import com.corebanking.transactions.TransactionRepository;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class BasicStatisticServiceTest {
    @Mock private AccountRepository accountRepository;
    @Mock private TransactionRepository transactionRepository;
    @Mock private CustomerRepository customerRepository;

    @InjectMocks
    private BasicStatisticService basicStatisticService;

    @Test
    void tierStatistics_shouldReturnAllTiersAndFillMissingTiersWithZero() {
        when(accountRepository.countAccountsGroupedByTier())
                .thenReturn(List.<Object[]>of(new Object[] {AccountTier.GOLD, 3L}));
        when(transactionRepository.countTransactionsGroupedByTier())
                .thenReturn(List.<Object[]>of(new Object[] {AccountTier.GOLD, 7L}));

        var result = basicStatisticService.getAccountAndTransactionStatisticsByTier();

        assertThat(result).hasSize(AccountTier.values().length);
        var gold = result.stream()
                .filter(item -> item.tier() == AccountTier.GOLD)
                .findFirst()
                .orElseThrow();
        var basic = result.stream()
                .filter(item -> item.tier() == AccountTier.BASIC)
                .findFirst()
                .orElseThrow();
        assertThat(gold.accountCount()).isEqualTo(3L);
        assertThat(gold.transactionCount()).isEqualTo(7L);
        assertThat(basic.accountCount()).isZero();
        assertThat(basic.transactionCount()).isZero();
    }

    @Test
    void locationStatistics_shouldNormalizeBlankAndMergeSameLocations() {
        when(customerRepository.countCustomersGroupedByLocation())
                .thenReturn(List.<Object[]>of(
                        new Object[] {" Ho Chi Minh ", 2L},
                        new Object[] {"Ho Chi Minh", 3L},
                        new Object[] {null, 1L},
                        new Object[] {"", 2L}));

        var result = basicStatisticService.getCustomerStatisticsByLocation();

        assertThat(result).extracting(item -> item.location())
                .containsExactly("Ho Chi Minh", "UNKNOWN");
        assertThat(result.get(0).customerCount()).isEqualTo(5L);
        assertThat(result.get(1).customerCount()).isEqualTo(3L);
    }
}
