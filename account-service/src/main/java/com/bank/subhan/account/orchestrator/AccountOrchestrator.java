package com.bank.subhan.account.orchestrator;

import com.bank.subhan.account.client.AuthServiceClient;
import com.bank.subhan.account.client.CustomerServiceClient;
import com.bank.subhan.account.client.TransactionServiceClient;
import com.bank.subhan.account.dto.*;
import com.bank.subhan.account.entity.Account;
import com.bank.subhan.account.enums.AccountType;
import com.bank.subhan.account.exception.Downstream4xxServiceException;
import com.bank.subhan.account.exception.Downstream5xxServiceException;
import com.bank.subhan.account.service.AccountService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Saga Orchestrator for Account Opening with Compensation
 * Steps:
 * 1. Register User → Auth Service
 * 2. Generate Account Number
 * 3. Create Customer → Customer Service
 * 4. Open Account → Account Service
 * 
 * Compensation (Rollback) on failure:
 * - If step 3 fails: Delete registered user
 * - If step 4 fails: Delete customer and user
 */
@Slf4j
@Component
public class AccountOrchestrator {

    @Autowired
    private AccountService accountService;

    @Autowired
    private AuthServiceClient authServiceClient;

    @Autowired
    private CustomerServiceClient customerServiceClient;

    @Autowired
    private TransactionServiceClient transactionServiceClient;

    /**
     * Orchestrate complete account opening saga with compensation
     */
    public AccountResponse openAccountSaga(CreateAccountRequest request) {
        log.info("Starting Complete Account Opening Saga");

        UserResponseDto registeredUser = null;
        String customerId  = null;

        try {
            // Step 1: Register User
            log.info("Step 1: Registering user with username: {}", request.getUsername());
            String generatedAccountNumber = generateAccountNumber();
            
            RegisterUserRequest userRequest = RegisterUserRequest.builder()
                    .username(request.getUsername())
                    .password(request.getPassword())
                    .accountNumber(generatedAccountNumber)
                    .build();

            registeredUser = authServiceClient.registerUser(userRequest);
            log.info("User registered successfully with userId: {}", registeredUser.getUserId());

            // Step 2: Create Customer
            log.info("Step 2: Creating customer with generated account number: {}", generatedAccountNumber);
            CreateCustomerRequest customerRequest = CreateCustomerRequest.builder()
                    .name(request.getName())
                    .email(request.getEmail())
                    .phoneNumber(request.getPhoneNumber())
                    .accountNumber(generatedAccountNumber)
                    .build();

            customerId = customerServiceClient.createCustomer(customerRequest);
            log.info("Customer created successfully with customerId: {}",customerId);

            // Step 3: Open Account
            log.info("Step 3: Opening account with accountType: {} and zero balance", request.getAccountType());
            Account createdAccount = accountService.openAccount(
                    registeredUser.getUserId(),
                    request.getAccountType(),
                    generatedAccountNumber,
                    BigDecimal.ZERO
            );
            log.info("Account opened successfully: {}", createdAccount.getAccountNumber());

            log.info("Complete Account Opening Saga SUCCESS");

            return AccountResponse.builder()
                    .accountNumber(createdAccount.getAccountNumber())
                    .userId(registeredUser.getUserId())
                    .accountType(createdAccount.getAccountType())
                    .balance(createdAccount.getBalance())
                    .active(createdAccount.isActive())
                    .message("Account opened successfully with user registration and customer profile")
                    .build();

        } catch (Exception ex) {
            log.error("Account Opening Saga failed at some step: {}", ex.getMessage(), ex);

            // Compensation Logic - Rollback
            compensateOnFailure(registeredUser, customerId, ex);

            // Re-throw the exception
            if (ex instanceof Downstream4xxServiceException) {
                throw (Downstream4xxServiceException) ex;
            } else if (ex instanceof Downstream5xxServiceException) {
                throw (Downstream5xxServiceException) ex;
            } else {
                throw new Downstream5xxServiceException("Account opening failed: " + ex.getMessage(), 500);
            }
        }
    }

    /**
     * Compensation logic to rollback changes on failure
     */
    private void compensateOnFailure(UserResponseDto user, String customerId, Exception failureException) {
        log.warn("Starting Compensation (Rollback) due to: {}", failureException.getMessage());

        try {
            // If customer was created, delete it
            if (customerId != null && !customerId.isBlank()) {
                try {
                    log.info("Compensation: Deleting customer with customerId: {}", customerId);
                    customerServiceClient.deleteCustomer(customerId);
                    log.info("Compensation: Customer deleted successfully");
                } catch (Exception ex) {
                    log.error("Compensation: Failed to delete customer: {}", ex.getMessage());
                }
            }

            // If user was registered, delete it
            if (user != null && user.getUserId() != null) {
                try {
                    log.info("Compensation: Deleting user with userId: {}", user.getUserId());
                    authServiceClient.deleteUser(user.getUserId());
                    log.info("Compensation: User deleted successfully");
                } catch (Exception ex) {
                    log.error("Compensation: Failed to delete user: {}", ex.getMessage());
                }
            }

            log.info("Compensation (Rollback) completed");

        } catch (Exception ex) {
            log.error("Compensation process encountered error: {}", ex.getMessage(), ex);
        }
    }

    /**
     * Generate unique 13-digit account number in format: ACC{10-digits}
     */
    private String generateAccountNumber() {
        return "ACC" + String.format("%010d", Math.abs(UUID.randomUUID().hashCode() % 10000000000L));
    }
}
