package com.alibank.banking.repository;

import com.alibank.banking.entity.UpiProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UpiProfileRepository extends JpaRepository<UpiProfile, Long> {
    Optional<UpiProfile> findByUpiId(String upiId);
    Optional<UpiProfile> findByLinkedAccountId(Long accountId);
}
