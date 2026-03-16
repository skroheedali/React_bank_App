package com.alibank.banking.repository;

import com.alibank.banking.entity.LoanApplication;
import com.alibank.banking.enums.ApprovalStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LoanApplicationRepository extends JpaRepository<LoanApplication, Long> {
    List<LoanApplication> findByStatusOrderByIdDesc(ApprovalStatus status);

    List<LoanApplication> findByCustomerIdOrderByIdDesc(Long customerId);
}
