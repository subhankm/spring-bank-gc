package com.bank.subhan.account.controller;

import com.bank.subhan.account.dto.*;
import com.bank.subhan.account.entity.Account;
import com.bank.subhan.account.enums.TxnCategory;
import com.bank.subhan.account.enums.TxnType;
import com.bank.subhan.account.orchestrator.AccountOrchestrator;
import com.bank.subhan.account.service.AccountService;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Slf4j
@RestController
@RequestMapping("/bank")
public class AccountController {

    @Autowired
    private AccountService accountService;

    @Autowired
    private AccountOrchestrator accountOrchestrator;

    @GetMapping("/api/hi")
    public ResponseEntity<String> getUser() {
        String response = "Hello from Account Service!";
        log.info("Hi endpoint called, responding with: {}", response);
        return ResponseEntity.ok(response);
    }

    /**
     * POST /accounts/bank/api/open - Open new account (saga pattern with compensation)
     * 
     * Request includes:
     * - User registration: username, password, roles
     * - Customer profile: name, email, phoneNumber
     * - Account: accountType (opens with zero balance)
     */
    @PostMapping("/api/open")
    public ResponseEntity<AccountResponse> openAccount(@Valid @RequestBody CreateAccountRequest request) {
        log.info("Open account endpoint called for username: {}", request.getUsername());
        System.out.println("Open account endpoint called ..........");
        AccountResponse response = accountOrchestrator.openAccountSaga(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * POST /accounts/bank/api/deposit/{accountNumber}/{amount}/{branchId}
     */
    @PostMapping("/api/deposit/{accountNumber}/{amount}/{branchId}")
    public ResponseEntity<TransactionResponse> deposit(
            @PathVariable String accountNumber,
            @PathVariable BigDecimal amount,
            @PathVariable String branchId) {
        log.info("Deposit endpoint called for account: {} amount: {} from branch: {}", accountNumber, amount, branchId);

        Account account = accountService.deposit(accountNumber, amount, branchId);

        TransactionResponse response = TransactionResponse.builder()
                .transactionId(UUID.randomUUID().toString())
                .accountNumber(accountNumber)
                .amount(amount)
                .message("Deposit successful")
                .build();

        return ResponseEntity.ok(response);
    }

    /**
     * POST /accounts/bank/api/withdraw/{accountNumber}/{amount}/{atmId}
     */
    @PostMapping("/api/withdraw/{accountNumber}/{amount}/{atmId}")
    public ResponseEntity<TransactionResponse> withdraw(
            @PathVariable String accountNumber,
            @PathVariable BigDecimal amount,
            @PathVariable String atmId) {
        log.info("Withdraw endpoint called for account: {} amount: {} via ATM: {}", accountNumber, amount, atmId);

        Account account = accountService.withdraw(accountNumber, amount, atmId);

        TransactionResponse response = TransactionResponse.builder()
                .transactionId(UUID.randomUUID().toString())
                .accountNumber(accountNumber)
                .amount(amount)
                .message("Withdrawal successful")
                .build();

        return ResponseEntity.ok(response);
    }

    /**
     * POST /accounts/bank/api/transfer/{fromAccount}/{toAccount}/{amount}
     */
    @PostMapping("/api/transfer/{fromAccount}/{toAccount}/{amount}")
    public ResponseEntity<TransactionResponse> transfer(
            @PathVariable String fromAccount,
            @PathVariable String toAccount,
            @PathVariable BigDecimal amount) {
        log.info("Transfer endpoint called from: {} to: {} amount: {}", fromAccount, toAccount, amount);

        accountService.transfer(fromAccount, toAccount, amount);

        TransactionResponse response = TransactionResponse.builder()
                .transactionId(UUID.randomUUID().toString())
                .accountNumber(fromAccount)
                .amount(amount)
                .message("Transfer successful")
                .build();

        return ResponseEntity.ok(response);
    }

    /**
     * GET /accounts/bank/api/transactions/{accountNumber}
     * Note: Actual transaction history would be fetched from transaction-service
     */
    @GetMapping("/api/transactions/{accountNumber}")
    public ResponseEntity<List<TransactionHistoryResponse>> getTransactions(
            @PathVariable String accountNumber) {
        log.info("Get transactions endpoint called for account: {}", accountNumber);

        // Validate account exists
        accountService.getAccount(accountNumber);

        // Mock transaction history - in real scenario, fetch from transaction-service
        List<TransactionHistoryResponse> transactions = new ArrayList<>();
        transactions.add(TransactionHistoryResponse.builder()
                .transactionId(UUID.randomUUID().toString())
                .accountNumber(accountNumber)
                .txnType("CREDIT")
                .txnCategory("DEPOSIT")
                .amount("1000")
                .referenceId("BRANCH001")
                .build());

        return ResponseEntity.ok(transactions);
    }

    /**
     * GET /accounts/bank/api/balance/{accountNumber}
     */
    @GetMapping("/api/balance/{accountNumber}")
    public ResponseEntity<BalanceResponse> getBalance(
            @PathVariable String accountNumber) {
        log.info("Get balance endpoint called for account: {}", accountNumber);

        BigDecimal balance = accountService.getBalance(accountNumber);

        BalanceResponse response = BalanceResponse.builder()
                .accountNumber(accountNumber)
                .balance(balance)
                .build();

        return ResponseEntity.ok(response);
    }
}
