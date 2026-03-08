package com.bank.subhan.account.dto;


import com.bank.subhan.account.enums.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class CreateTransactionRequest {
    private String accountNumber;
    private TxnType txnType;
    private TxnCategory txnCategory;
    private BigDecimal amount;
    private String referenceId;
}
