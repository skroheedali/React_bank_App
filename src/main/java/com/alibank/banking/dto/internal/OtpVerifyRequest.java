package com.alibank.banking.dto.internal;

import jakarta.validation.constraints.NotBlank;

public class OtpVerifyRequest {

    @NotBlank(message = "Admin ID is required")
    private String adminId;

    @NotBlank(message = "OTP is required")
    private String otp;

    @NotBlank(message = "OTP session token is required")
    private String otpSessionToken;

    public String getAdminId() {
        return adminId;
    }

    public void setAdminId(String adminId) {
        this.adminId = adminId;
    }

    public String getOtp() {
        return otp;
    }

    public void setOtp(String otp) {
        this.otp = otp;
    }

    public String getOtpSessionToken() {
        return otpSessionToken;
    }

    public void setOtpSessionToken(String otpSessionToken) {
        this.otpSessionToken = otpSessionToken;
    }
}
