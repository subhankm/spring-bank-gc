package com.bank.subhan.transaction.service;

import com.bank.subhan.transaction.dto.CreateTransactionRequest;
import com.bank.subhan.transaction.dto.TransactionHistoryDto;
import com.bank.subhan.transaction.dto.TransactionResponse;
import com.bank.subhan.transaction.entity.Transaction;
import com.bank.subhan.transaction.exception.TransactionNotFoundException;
import com.bank.subhan.transaction.repository.TransactionRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
public class TransactionService {

    @Autowired
    private TransactionRepository transactionRepository;

    /**
     * Create new transaction
     */
    public TransactionResponse createTransaction(CreateTransactionRequest request) {
        log.info("Creating transaction for account: {} txnType: {} txnCategory: {}", 
                 request.getAccountNumber(), request.getTxnType(), request.getTxnCategory());

        Transaction transaction = Transaction.builder()
                .transactionId(java.util.UUID.randomUUID().toString())
                .accountNumber(request.getAccountNumber())
                .txnType(request.getTxnType())
                .txnCategory(request.getTxnCategory())
                .amount(request.getAmount())
                .referenceId(request.getReferenceId())
                .build();

        Transaction savedTransaction = transactionRepository.save(transaction);
        log.info("Transaction created successfully with id: {}", savedTransaction.getTransactionId());

        return TransactionResponse.builder()
                .transactionId(savedTransaction.getTransactionId())
                .accountNumber(savedTransaction.getAccountNumber())
                .txnType(savedTransaction.getTxnType())
                .txnCategory(savedTransaction.getTxnCategory())
                .amount(savedTransaction.getAmount())
                .referenceId(savedTransaction.getReferenceId())
                .message("Transaction created successfully")
                .build();
    }

    /**
     * Get transaction by transaction ID
     */
    public TransactionResponse getTransaction(String transactionId) {
        log.info("Fetching transaction with id: {}", transactionId);

        Transaction transaction = transactionRepository.findByTransactionId(transactionId)
                .orElseThrow(() -> new TransactionNotFoundException("Transaction not found"));

        return TransactionResponse.builder()
                .transactionId(transaction.getTransactionId())
                .accountNumber(transaction.getAccountNumber())
                .txnType(transaction.getTxnType())
                .txnCategory(transaction.getTxnCategory())
                .amount(transaction.getAmount())
                .referenceId(transaction.getReferenceId())
                .build();
    }

    /**
     * Get transaction history for account
     */
    public List<TransactionHistoryDto> getTransactionHistory(String accountNumber) {
        log.info("Fetching transaction history for account: {}", accountNumber);

        List<Transaction> transactions = transactionRepository.findByAccountNumberOrderByCreatedAtDesc(accountNumber);

        return transactions.stream()
                .map(txn -> TransactionHistoryDto.builder()
                        .transactionId(txn.getTransactionId())
                        .accountNumber(txn.getAccountNumber())
                        .txnType(txn.getTxnType())
                        .txnCategory(txn.getTxnCategory())
                        .amount(txn.getAmount())
                        .referenceId(txn.getReferenceId())
                        .build())
                .collect(Collectors.toList());
    }

    /**
     * Delete transaction (internal call)
     */
    public void deleteTransaction(String transactionId) {
        log.info("Deleting transaction with id: {}", transactionId);

        Transaction transaction = transactionRepository.findByTransactionId(transactionId)
                .orElseThrow(() -> new TransactionNotFoundException("Transaction not found"));

        transactionRepository.delete(transaction);
        log.info("Transaction deleted successfully: {}", transactionId);
    }
}
