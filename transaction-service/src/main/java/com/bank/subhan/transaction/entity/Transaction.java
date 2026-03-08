package com.bank.subhan.transaction.entity;

import com.bank.subhan.transaction.enums.TxnCategory;
import com.bank.subhan.transaction.enums.TxnType;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "transactions")
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class Transaction {

    @Id
    private String transactionId;

    @Column(nullable = false)
    private String accountNumber;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TxnType txnType; // CREDIT, DEBIT

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TxnCategory txnCategory; // DEPOSIT, WITHDRAWAL, TRANSFER_IN, TRANSFER_OUT

    @Column(nullable = false)
    private BigDecimal amount;

    private String referenceId; // branchId for deposit, atmId for withdrawal, toAccount for transfer

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
}
