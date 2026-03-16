package com.alibank.banking.repository;

import com.alibank.banking.entity.Beneficiary;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BeneficiaryRepository extends JpaRepository<Beneficiary, Long> {
    List<Beneficiary> findByCustomerUserUsernameOrderByIdDesc(String username);

    boolean existsByCustomerUserUsernameAndAccountNumber(String username, String accountNumber);
}
