package com.bank.subhan.account.dto;

import com.bank.subhan.account.enums.TxnCategory;
import com.bank.subhan.account.enums.TxnType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class TransactionDto {
    private String transactionId;
    private String accountNumber;
    private TxnType txnType;
    private TxnCategory txnCategory;
    private BigDecimal amount;
    private String referenceId;
}
