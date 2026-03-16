package com.alibank.banking.repository;

import com.alibank.banking.entity.ManagerAlert;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ManagerAlertRepository extends JpaRepository<ManagerAlert, Long> {
    List<ManagerAlert> findTop50ByOrderByCreatedAtDesc();

    List<ManagerAlert> findTop50ByResolvedOrderByCreatedAtDesc(boolean resolved);

    long countByResolved(boolean resolved);
}