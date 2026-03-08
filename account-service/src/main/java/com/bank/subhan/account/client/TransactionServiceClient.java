package com.bank.subhan.account.client;

import com.bank.subhan.account.dto.CreateTransactionRequest;
import com.bank.subhan.account.dto.TransactionDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "transaction-service", url = "${transaction-service.url:http://localhost:8003}")
public interface TransactionServiceClient {

    @PostMapping("/txn/bank/internal/txn-create")
    TransactionDto createTransaction(@RequestBody CreateTransactionRequest request);
}
