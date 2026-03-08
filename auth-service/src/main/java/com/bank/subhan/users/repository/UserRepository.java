package com.bank.subhan.users.repository;

import com.bank.subhan.users.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, String> {
    Optional<User> findByUsername(String username);
    Optional<User> findByAccountNumber(String accountNumber);
    boolean existsByUsername(String username);
    boolean existsByAccountNumber(String accountNumber);
}
