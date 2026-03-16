package com.alibank.banking.dto.internal;

public class AuthInitResponse {

    private String message;
    private String otpSessionToken;
    private String otpHint;

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getOtpSessionToken() {
        return otpSessionToken;
    }

    public void setOtpSessionToken(String otpSessionToken) {
        this.otpSessionToken = otpSessionToken;
    }

    public String getOtpHint() {
        return otpHint;
    }

    public void setOtpHint(String otpHint) {
        this.otpHint = otpHint;
    }
}
