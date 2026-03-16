package com.alibank.banking.repository;

import com.alibank.banking.entity.RoleEntity;
import com.alibank.banking.enums.AdminRoleName;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RoleEntityRepository extends JpaRepository<RoleEntity, Long> {
    Optional<RoleEntity> findByName(AdminRoleName name);
}
