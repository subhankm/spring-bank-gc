package com.bank.subhan.account.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class TransactionHistoryResponse {
    private String transactionId;
    private String accountNumber;
    private String txnType;
    private String txnCategory;
    private String amount;
    private String referenceId;
}
