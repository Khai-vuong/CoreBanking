package com.corebanking.fileexport;

import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

import com.corebanking.transactions.Transaction;

public interface FileExportRepository extends Repository<Transaction, Long> {

    @Query("select transaction from Transaction transaction "
            + "where transaction.status = com.corebanking.transactions.TransactionStatus.SUCCESS "
            + "and (transaction.sourceAccountId = :accountId "
            + "or transaction.destinationAccountId = :accountId) "
            + "order by transaction.transactionTime desc, transaction.id desc")
    List<Transaction> findSuccessfulTransactionsForAccount(
            @Param("accountId") Long accountId);
}
