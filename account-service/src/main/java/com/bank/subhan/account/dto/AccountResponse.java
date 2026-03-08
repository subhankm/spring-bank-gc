package com.bank.subhan.account.dto;

import com.bank.subhan.account.enums.AccountType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class AccountResponse {
    private String accountNumber;
    private String userId;
    private AccountType accountType;
    private BigDecimal balance;
    private boolean active;
    private String message;
}
