package com.bank.subhan.transaction.repository;

import com.bank.subhan.transaction.entity.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, String> {
    Optional<Transaction> findByTransactionId(String transactionId);
    List<Transaction> findByAccountNumber(String accountNumber);
    List<Transaction> findByAccountNumberOrderByCreatedAtDesc(String accountNumber);
}
