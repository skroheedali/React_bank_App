package com.alibank.banking.repository;

import com.alibank.banking.entity.Customer;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CustomerRepository extends JpaRepository<Customer, Long> {
    Optional<Customer> findByUserUsername(String username);

    boolean existsByEmail(String email);

    List<Customer> findByNameContainingIgnoreCaseOrEmailContainingIgnoreCaseOrPhoneContainingIgnoreCase(String name, String email, String phone);

    List<Customer> findByFrozen(boolean frozen);

    long countByActive(boolean active);

    long countByBlocked(boolean blocked);
}
