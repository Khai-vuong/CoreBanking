package com.corebanking.transactions;

import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;

@Repository
public class TransactionRepositoryImpl implements TransactionRepositoryCustom {
    private static final ZoneOffset VIETNAM_OFFSET = ZoneOffset.ofHours(7);

    private final EntityManager entityManager;

    public TransactionRepositoryImpl(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    @Override
    public Page<Transaction> search(TransactionFilter filter, Pageable pageable) {
        // Did bro just join the entire db?
        String joins = " from Transaction transaction "
                + "left join Account sourceAccount "
                + "on sourceAccount.id = transaction.sourceAccountId "
                + "left join Customer sender "
                + "on sender.id = sourceAccount.customerId "
                + "left join Account destinationAccount "
                + "on destinationAccount.id = transaction.destinationAccountId "
                + "left join Customer receiver "
                + "on receiver.id = destinationAccount.customerId ";

        String whereClause = _buildWhereClause(filter);
        String queryText = "select transaction" + joins + whereClause
                + _buildOrderClause(pageable);
        String countQueryText = "select count(transaction)" + joins + whereClause;

        TypedQuery<Transaction> query = entityManager.createQuery(queryText, Transaction.class);
        TypedQuery<Long> countQuery = entityManager.createQuery(countQueryText, Long.class);
        _applyParameters(query, filter);
        _applyParameters(countQuery, filter);

        query.setFirstResult((int) pageable.getOffset());
        query.setMaxResults(pageable.getPageSize());

        return new PageImpl<>(
                query.getResultList(),
                pageable,
                countQuery.getSingleResult());
    }

    private String _buildWhereClause(TransactionFilter filter) {
        List<String> conditions = new ArrayList<>();

        if (filter.fromDate() != null) {
            conditions.add("transaction.transactionTime >= :fromTime");
        }
        if (filter.toDate() != null) {
            conditions.add("transaction.transactionTime < :toTime");
        }
        if (filter.minAmount() != null) {
            conditions.add("transaction.amount >= :minAmount");
        }
        if (filter.maxAmount() != null) {
            conditions.add("transaction.amount <= :maxAmount");
        }
        if (filter.transactionType() != null) {
            conditions.add("transaction.transactionType = :transactionType");
        }
        if (filter.status() != null) {
            conditions.add("transaction.status = :status");
        }
        if (_hasText(filter.transactionLocation())) {
            conditions.add("lower(transaction.transactionLocation) like lower(:transactionLocation)");
        }
        if (_hasText(filter.senderName())) {
            conditions.add("lower(sender.name) like lower(:senderName)");
        }
        if (_hasText(filter.receiverName())) {
            conditions.add("lower(receiver.name) like lower(:receiverName)");
        }

        return conditions.isEmpty()
                ? ""
                : " where " + String.join(" and ", conditions);
    }

    private String _buildOrderClause(Pageable pageable) {
        List<String> orderExpressions = new ArrayList<>();

        for (Sort.Order order : pageable.getSort()) {
            String expression = switch (order.getProperty()) {
                case "transactionLocation" -> "transaction.transactionLocation";
                case "status" -> "transaction.status";
                case "senderName" -> "sender.name";
                case "receiverName" -> "receiver.name";
                case "amount" -> "transaction.amount";
                case "transactionType" -> "transaction.transactionType";
                case "transactionTime" -> "transaction.transactionTime";
                case "id" -> "transaction.id";
                default -> null;
            };

            if (expression != null) {
                orderExpressions.add(expression + " " + order.getDirection().name());
            }
        }

        if (orderExpressions.isEmpty()) {
            orderExpressions.add("transaction.id DESC");
        }

        return " order by " + String.join(", ", orderExpressions);
    }

    private void _applyParameters(
            jakarta.persistence.Query query,
            TransactionFilter filter) {
        if (filter.fromDate() != null) {
            query.setParameter("fromTime", filter.fromDate()
                    .atStartOfDay()
                    .toInstant(VIETNAM_OFFSET));
        }
        if (filter.toDate() != null) {
            query.setParameter("toTime", filter.toDate()
                    .plusDays(1)
                    .atStartOfDay()
                    .toInstant(VIETNAM_OFFSET));
        }
        if (filter.minAmount() != null) {
            query.setParameter("minAmount", filter.minAmount());
        }
        if (filter.maxAmount() != null) {
            query.setParameter("maxAmount", filter.maxAmount());
        }
        if (filter.transactionType() != null) {
            query.setParameter("transactionType", filter.transactionType());
        }
        if (filter.status() != null) {
            query.setParameter("status", filter.status());
        }
        if (_hasText(filter.transactionLocation())) {
            query.setParameter("transactionLocation", "%" + filter.transactionLocation().trim() + "%");
        }
        if (_hasText(filter.senderName())) {
            query.setParameter("senderName", "%" + filter.senderName().trim() + "%");
        }
        if (_hasText(filter.receiverName())) {
            query.setParameter("receiverName", "%" + filter.receiverName().trim() + "%");
        }
    }

    private boolean _hasText(String value) {
        return value != null && !value.isBlank();
    }
}
