package com.bank.subhan.customer.controller;

import com.bank.subhan.customer.dto.CreateCustomerRequest;
import com.bank.subhan.customer.dto.CustomerResponse;
import com.bank.subhan.customer.service.CustomerService;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
//@RequestMapping("/customers")
public class CustomerController {

    @Autowired
    private CustomerService customerService;

    /**
     * POST /customers/bank/internal/create-customer - Create new customer
     */
    @PostMapping("/bank/internal/create-customer")
    public String createCustomer(@Valid @RequestBody CreateCustomerRequest request) {
        log.info("Create customer endpoint called for email: {}", request.getEmail());
        return customerService.createCustomer(request);
    }

    /**
     * GET /customers/bank/api/customer/{customerId} - Get customer by ID
     */
    @GetMapping("/bank/api/customer/{customerId}")
    public ResponseEntity<CustomerResponse> getCustomer(@PathVariable String customerId) {
        log.info("Get customer endpoint called for id: {}", customerId);
        CustomerResponse response = customerService.getCustomer(customerId);
        return ResponseEntity.ok(response);
    }

    /**
     * GET /customers/bank/api/account/{accountNumber} - Get customer by account number
     */
    @GetMapping("/bank/api/account/{accountNumber}")
    public ResponseEntity<CustomerResponse> getCustomerByAccount(@PathVariable String accountNumber) {
        log.info("Get customer by account endpoint called for account: {}", accountNumber);
        CustomerResponse response = customerService.getCustomerByAccountNumber(accountNumber);
        return ResponseEntity.ok(response);
    }

    /**
     * PUT /customers/bank/api/customer/{customerId} - Update customer
     */
    @PutMapping("/bank/api/customer/{customerId}")
    public ResponseEntity<CustomerResponse> updateCustomer(
            @PathVariable String customerId,
            @Valid @RequestBody CreateCustomerRequest request) {
        log.info("Update customer endpoint called for id: {}", customerId);
        CustomerResponse response = customerService.updateCustomer(customerId, request);
        return ResponseEntity.ok(response);
    }

    /**
     * POST /customers/internal/delete/{customerId} - Delete customer (internal call)
     */
    @PostMapping("/internal/delete/{customerId}")
    public ResponseEntity<String> deleteCustomer(@PathVariable String customerId) {
        log.info("Delete customer endpoint called for id: {}", customerId);
        customerService.deleteCustomer(customerId);
        return ResponseEntity.ok("Customer deleted successfully");
    }
}
