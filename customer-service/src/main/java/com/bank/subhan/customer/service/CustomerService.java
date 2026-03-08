package com.bank.subhan.customer.service;

import com.bank.subhan.customer.dto.CreateCustomerRequest;
import com.bank.subhan.customer.dto.CustomerResponse;
import com.bank.subhan.customer.entity.Customer;
import com.bank.subhan.customer.exception.CustomerAlreadyExistsException;
import com.bank.subhan.customer.exception.CustomerNotFoundException;
import com.bank.subhan.customer.repository.CustomerRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Slf4j
@Service
public class CustomerService {

    @Autowired
    private CustomerRepository customerRepository;

    /**
     * Create new customer
     */
    public String createCustomer(CreateCustomerRequest request) {
        log.info("Creating new customer with email: {}", request.getEmail());

        // Check if customer already exists by email
        if (request.getEmail() != null && customerRepository.existsByEmail(request.getEmail())) {
            log.warn("Customer already exists with email: {}", request.getEmail());
            throw new CustomerAlreadyExistsException("Customer with this email already exists");
        }

        Customer customer = new Customer();
        customer.setCustomerId(UUID.randomUUID().toString());
        customer.setName(request.getName());
        customer.setEmail(request.getEmail());
        customer.setPhoneNumber(request.getPhoneNumber());
        customer.setAccountNumber(request.getAccountNumber());

        Customer savedCustomer = customerRepository.save(customer);
        log.info("Customer created successfully with id: {}", savedCustomer.getCustomerId());


        return savedCustomer.getCustomerId();
    }

    /**
     * Get customer by customer ID
     */
    public CustomerResponse getCustomer(String customerId) {
        log.info("Fetching customer with id: {}", customerId);

        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new CustomerNotFoundException("Customer not found"));

        return CustomerResponse.builder()
                .customerId(customer.getCustomerId())
                .name(customer.getName())
                .email(customer.getEmail())
                .phoneNumber(customer.getPhoneNumber())
                .accountNumber(customer.getAccountNumber())
                .build();
    }

    /**
     * Get customer by account number
     */
    public CustomerResponse getCustomerByAccountNumber(String accountNumber) {
        log.info("Fetching customer with account number: {}", accountNumber);

        Customer customer = customerRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new CustomerNotFoundException("Customer not found"));

        return CustomerResponse.builder()
                .customerId(customer.getCustomerId())
                .name(customer.getName())
                .email(customer.getEmail())
                .phoneNumber(customer.getPhoneNumber())
                .accountNumber(customer.getAccountNumber())
                .build();
    }

    /**
     * Update customer
     */
    public CustomerResponse updateCustomer(String customerId, CreateCustomerRequest request) {
        log.info("Updating customer with id: {}", customerId);

        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new CustomerNotFoundException("Customer not found"));

        if (request.getName() != null) {
            customer.setName(request.getName());
        }
        if (request.getPhoneNumber() != null) {
            customer.setPhoneNumber(request.getPhoneNumber());
        }
        if (request.getAccountNumber() != null) {
            customer.setAccountNumber(request.getAccountNumber());
        }

        Customer updatedCustomer = customerRepository.save(customer);
        log.info("Customer updated successfully with id: {}", customerId);

        return CustomerResponse.builder()
                .customerId(updatedCustomer.getCustomerId())
                .name(updatedCustomer.getName())
                .email(updatedCustomer.getEmail())
                .phoneNumber(updatedCustomer.getPhoneNumber())
                .accountNumber(updatedCustomer.getAccountNumber())
                .message("Customer updated successfully")
                .build();
    }

    /**
     * Delete customer (internal call)
     */
    public void deleteCustomer(String customerId) {
        log.info("Deleting customer with id: {}", customerId);

        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new CustomerNotFoundException("Customer not found"));

        customerRepository.delete(customer);
        log.info("Customer deleted successfully: {}", customerId);
    }
}
