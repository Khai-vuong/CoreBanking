package com.corebanking.accounts;

import jakarta.persistence.LockModeType;
import java.util.Optional;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Lock;
import java.util.List;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AccountRepository extends JpaRepository<Account, Long> {
    Page<Account> findAllByCustomerId(Long customerId, Pageable pageable);

    List<Account> findAllByCustomerId(Long customerId);

    Optional<Account> findByIdAndCustomerId(Long id, Long customerId);

    @Query("select account.tier, count(account) from Account account group by account.tier")
    // SELECT account.tier, COUNT(account) FROM Account account GROUP BY
    // account.tier
    List<Object[]> countAccountsGroupedByTier();

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select account from Account account where account.id = :id")
    Optional<Account> findByIdForUpdate(@Param("id") Long id);
}
