package com.bank.subhan.users.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class UserResponse {
    private String userId;
    private String username;
    private String accountNumber;
    private String role;
    private boolean enabled;
    private String message;
}
