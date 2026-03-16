package com.alibank.banking.dto.internal;

import jakarta.validation.constraints.NotBlank;

public class AdminStaffRequest {

    @NotBlank
    private String adminId;

    @NotBlank
    private String password;

    @NotBlank
    private String role;

    public String getAdminId() {
        return adminId;
    }

    public void setAdminId(String adminId) {
        this.adminId = adminId;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }
}
