package com.bank.subhan.transaction.dto;

import com.bank.subhan.transaction.enums.TxnCategory;
import com.bank.subhan.transaction.enums.TxnType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class TransactionResponse {
    private String transactionId;
    private String accountNumber;
    private TxnType txnType;
    private TxnCategory txnCategory;
    private BigDecimal amount;
    private String referenceId;
    private String message;
}
