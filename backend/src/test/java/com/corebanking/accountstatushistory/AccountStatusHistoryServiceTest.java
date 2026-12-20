package com.corebanking.accountstatushistory;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;

import com.corebanking.accounts.Account;
import com.corebanking.accounts.AccountStatus;
import com.corebanking.users.User;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class AccountStatusHistoryServiceTest {
    @Mock private AccountStatusHistoryRepository historyRepository;

    @InjectMocks
    private AccountStatusHistoryService historyService;

    @Test
    void recordStatusChange_shouldPersistAuditEntry() {
        Account account = Account.builder().id(3L).build();
        User user = User.builder().id(20L).build();
        ArgumentCaptor<AccountStatusHistory> captor = ArgumentCaptor.forClass(AccountStatusHistory.class);

        historyService.recordStatusChange(
                account,
                AccountStatus.ACTIVE,
                AccountStatus.LOCKED,
                "Compliance review",
                user);

        verify(historyRepository).save(captor.capture());
        AccountStatusHistory history = captor.getValue();
        assertThat(history.getAccountId()).isEqualTo(3L);
        assertThat(history.getOldStatus()).isEqualTo(AccountStatus.ACTIVE);
        assertThat(history.getNewStatus()).isEqualTo(AccountStatus.LOCKED);
        assertThat(history.getReason()).isEqualTo("Compliance review");
        assertThat(history.getChangedByUserId()).isEqualTo(20L);
        assertThat(history.getCreatedAt()).isNotNull();
    }
}
