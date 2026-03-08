package com.bank.subhan.customer.repository;

import com.bank.subhan.customer.entity.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CustomerRepository extends JpaRepository<Customer, String> {
    Optional<Customer> findByEmail(String email);
    Optional<Customer> findByAccountNumber(String accountNumber);
    boolean existsByEmail(String email);
}
