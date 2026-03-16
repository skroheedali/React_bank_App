package com.alibank.banking.security;

import com.alibank.banking.enums.AdminRoleName;

public class InternalAuthContext {

    private final String adminId;
    private final AdminRoleName role;

    public InternalAuthContext(String adminId, AdminRoleName role) {
        this.adminId = adminId;
        this.role = role;
    }

    public String getAdminId() {
        return adminId;
    }

    public AdminRoleName getRole() {
        return role;
    }
}
