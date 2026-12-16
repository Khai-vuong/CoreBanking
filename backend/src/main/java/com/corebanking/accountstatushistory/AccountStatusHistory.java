package com.corebanking.accountstatushistory;

import java.time.Instant;

import com.corebanking.accounts.AccountStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "account_status_history")
public class AccountStatusHistory {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long accountId;
    @Enumerated(EnumType.STRING)
    private AccountStatus oldStatus;
    @Enumerated(EnumType.STRING)
    private AccountStatus newStatus;
    private String reason;
    @Column(name = "changed_by")
    private Long changedByUserId;
    @Column(name = "created_at")
    private Instant createdAt;
}
