package com.bank.subhan.transaction.controller;

import com.bank.subhan.transaction.dto.CreateTransactionRequest;
import com.bank.subhan.transaction.dto.TransactionHistoryDto;
import com.bank.subhan.transaction.dto.TransactionResponse;
import com.bank.subhan.transaction.service.TransactionService;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
//@RequestMapping("/txn")
public class TransactionController {

    @Autowired
    private TransactionService transactionService;

    /**
     * POST /txn/bank/internal/txn-create - Create transaction (internal call)
     */
    @PostMapping("/bank/internal/txn-create")
    public ResponseEntity<TransactionResponse> createTransaction(@Valid @RequestBody CreateTransactionRequest request) {
        log.info("Create transaction endpoint called for account: {}", request.getAccountNumber());
        TransactionResponse response = transactionService.createTransaction(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * GET /txn/bank/api/transaction/{transactionId} - Get transaction by ID
     */
    @GetMapping("/bank/api/transaction/{transactionId}")
    public ResponseEntity<TransactionResponse> getTransaction(@PathVariable String transactionId) {
        log.info("Get transaction endpoint called for id: {}", transactionId);
        TransactionResponse response = transactionService.getTransaction(transactionId);
        return ResponseEntity.ok(response);
    }

    /**
     * GET /txn/bank/api/history/{accountNumber} - Get transaction history for account
     */
    @GetMapping("/bank/api/history/{accountNumber}")
    public ResponseEntity<List<TransactionHistoryDto>> getTransactionHistory(@PathVariable String accountNumber) {
        log.info("Get transaction history endpoint called for account: {}", accountNumber);
        List<TransactionHistoryDto> transactions = transactionService.getTransactionHistory(accountNumber);
        return ResponseEntity.ok(transactions);
    }

    /**
     * POST /txn/internal/delete/{transactionId} - Delete transaction (internal call)
     */
    @PostMapping("/internal/delete/{transactionId}")
    public ResponseEntity<String> deleteTransaction(@PathVariable String transactionId) {
        log.info("Delete transaction endpoint called for id: {}", transactionId);
        transactionService.deleteTransaction(transactionId);
        return ResponseEntity.ok("Transaction deleted successfully");
    }
}
