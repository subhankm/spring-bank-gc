package com.bank.subhan.account.service;

import com.bank.subhan.account.client.TransactionServiceClient;
import com.bank.subhan.account.dto.*;
import com.bank.subhan.account.entity.Account;
import com.bank.subhan.account.enums.AccountType;
import com.bank.subhan.account.enums.TxnCategory;
import com.bank.subhan.account.enums.TxnType;
import com.bank.subhan.account.exception.AccountAlreadyExistsException;
import com.bank.subhan.account.exception.AccountNotFoundException;
import com.bank.subhan.account.exception.InsufficientFundsException;
import com.bank.subhan.account.repository.AccountRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
public class AccountService {

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private TransactionServiceClient transactionServiceClient;

    /**
     * Open new account
     */
    public Account openAccount(String userId, AccountType accountType, BigDecimal initialBalance) {
        log.info("Opening new account for userId: {} with type: {}", userId, accountType);

        String accountNumber = generateAccountNumber();

        if (accountRepository.existsByAccountNumber(accountNumber)) {
            throw new AccountAlreadyExistsException("Account number already exists");
        }

        Account account = Account.builder()
                .accountNumber(accountNumber)
                .userId(userId)
                .accountType(accountType)
                .balance(initialBalance)
                .active(true)
                .build();

        Account savedAccount = accountRepository.save(account);
        log.info("Account opened successfully: {}", accountNumber);

        return savedAccount;
    }

    /**
     * Open account with provided account number (used by saga orchestrator)
     */
    public Account openAccount(String userId, AccountType accountType, String accountNumber, BigDecimal initialBalance) {
        log.info("Opening account with number: {} for userId: {} with type: {}", accountNumber, userId, accountType);

        if (accountRepository.existsByAccountNumber(accountNumber)) {
            throw new AccountAlreadyExistsException("Account number already exists");
        }

        Account account = Account.builder()
                .accountNumber(accountNumber)
                .userId(userId)
                .accountType(accountType)
                .balance(initialBalance != null ? initialBalance : BigDecimal.ZERO)
                .active(true)
                .build();

        Account savedAccount = accountRepository.save(account);
        log.info("Account opened successfully: {}", accountNumber);

        return savedAccount;
    }

    /**
     * Get account by account number
     */
    public Account getAccount(String accountNumber) {
        log.info("Fetching account: {}", accountNumber);
        return accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new AccountNotFoundException("Account not found"));
    }

    /**
     * Get balance
     */
    public BigDecimal getBalance(String accountNumber) {
        Account account = getAccount(accountNumber);
        return account.getBalance();
    }

    /**
     * Deposit amount to account and record transaction
     */
    public Account deposit(String accountNumber, BigDecimal amount, String branchId) {
        log.info("Depositing {} to account: {} from branch: {}", amount, accountNumber, branchId);

        Account account = getAccount(accountNumber);
        account.setBalance(account.getBalance().add(amount));
        Account updatedAccount = accountRepository.save(account);

        log.info("Deposit successful for account: {}", accountNumber);

        // Record transaction in transaction-service
        try {
            CreateTransactionRequest txnRequest = CreateTransactionRequest.builder()
                    .accountNumber(accountNumber)
                    .txnType(TxnType.CREDIT)
                    .txnCategory(TxnCategory.DEPOSIT)
                    .amount(amount)
                    .referenceId(branchId)
                    .build();
            transactionServiceClient.createTransaction(txnRequest);
            log.info("Transaction record created for deposit to account: {}", accountNumber);
        } catch (Exception ex) {
            log.error("Failed to record transaction for deposit: {}", ex.getMessage());
        }

        return updatedAccount;
    }

    /**
     * Withdraw amount from account and record transaction
     */
    public Account withdraw(String accountNumber, BigDecimal amount, String atmId) {
        log.info("Withdrawing {} from account: {} via ATM: {}", amount, accountNumber, atmId);

        Account account = getAccount(accountNumber);

        if (account.getBalance().compareTo(amount) < 0) {
            log.warn("Insufficient funds for account: {}", accountNumber);
            throw new InsufficientFundsException("Insufficient funds in account");
        }

        account.setBalance(account.getBalance().subtract(amount));
        Account updatedAccount = accountRepository.save(account);

        log.info("Withdrawal successful for account: {}", accountNumber);

        // Record transaction in transaction-service
        try {
            CreateTransactionRequest txnRequest = CreateTransactionRequest.builder()
                    .accountNumber(accountNumber)
                    .txnType(TxnType.DEBIT)
                    .txnCategory(TxnCategory.WITHDRAWAL)
                    .amount(amount)
                    .referenceId(atmId)
                    .build();
            transactionServiceClient.createTransaction(txnRequest);
            log.info("Transaction record created for withdrawal from account: {}", accountNumber);
        } catch (Exception ex) {
            log.error("Failed to record transaction for withdrawal: {}", ex.getMessage());
        }

        return updatedAccount;
    }

    /**
     * Transfer funds from one account to another and record transactions
     */
    public void transfer(String fromAccount, String toAccount, BigDecimal amount) {
        log.info("Transferring {} from {} to {}", amount, fromAccount, toAccount);

        Account fromAcc = getAccount(fromAccount);
        Account toAcc = getAccount(toAccount);

        if (fromAcc.getBalance().compareTo(amount) < 0) {
            log.warn("Insufficient funds for transfer from account: {}", fromAccount);
            throw new InsufficientFundsException("Insufficient funds in source account");
        }

        fromAcc.setBalance(fromAcc.getBalance().subtract(amount));
        toAcc.setBalance(toAcc.getBalance().add(amount));

        accountRepository.save(fromAcc);
        accountRepository.save(toAcc);

        log.info("Transfer successful from {} to {}", fromAccount, toAccount);

        // Record TRANSFER_OUT transaction for source account
        try {
            CreateTransactionRequest txnOutRequest = CreateTransactionRequest.builder()
                    .accountNumber(fromAccount)
                    .txnType(TxnType.DEBIT)
                    .txnCategory(TxnCategory.TRANSFER_OUT)
                    .amount(amount)
                    .referenceId(toAccount)
                    .build();
            transactionServiceClient.createTransaction(txnOutRequest);
            log.info("Transfer-out transaction recorded for account: {}", fromAccount);
        } catch (Exception ex) {
            log.error("Failed to record transfer-out transaction: {}", ex.getMessage());
        }

        // Record TRANSFER_IN transaction for destination account
        try {
            CreateTransactionRequest txnInRequest = CreateTransactionRequest.builder()
                    .accountNumber(toAccount)
                    .txnType(TxnType.CREDIT)
                    .txnCategory(TxnCategory.TRANSFER_IN)
                    .amount(amount)
                    .referenceId(fromAccount)
                    .build();
            transactionServiceClient.createTransaction(txnInRequest);
            log.info("Transfer-in transaction recorded for account: {}", toAccount);
        } catch (Exception ex) {
            log.error("Failed to record transfer-in transaction: {}", ex.getMessage());
        }
    }

    /**
     * Get account by user ID
     */
    public List<Account> getAccountsByUserId(String userId) {
        log.info("Fetching accounts for userId: {}", userId);
        return accountRepository.findByUserId(userId);
    }

    /**
     * Generate unique account number (10-digit format)
     */
    private String generateAccountNumber() {
        return String.format("ACC%010d", UUID.randomUUID().hashCode() % 10000000000L);
    }
}
