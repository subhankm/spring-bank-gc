package com.bank.subhan.account.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class TransactionOperationRequest {
    private String accountNumber;
    private BigDecimal amount;
    private String referenceId; // branchId for deposit, atmId for withdrawal, toAccount for transfer
}
