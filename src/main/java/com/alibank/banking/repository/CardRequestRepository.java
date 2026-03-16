package com.alibank.banking.repository;

import com.alibank.banking.entity.CardRequest;
import com.alibank.banking.enums.ApprovalStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CardRequestRepository extends JpaRepository<CardRequest, Long> {
    List<CardRequest> findByStatusOrderByIdDesc(ApprovalStatus status);
}
