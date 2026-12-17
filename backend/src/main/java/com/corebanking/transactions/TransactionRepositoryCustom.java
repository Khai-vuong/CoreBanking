package com.corebanking.transactions;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface TransactionRepositoryCustom {
    Page<Transaction> search(TransactionFilter filter, Pageable pageable);
}
