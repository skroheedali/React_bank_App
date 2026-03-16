package com.alibank.banking.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public class UpdateSettingsRequest {

    @NotBlank(message = "MPIN is required")
    @Pattern(regexp = "\\d{4}", message = "MPIN must be exactly 4 digits")
    private String mpin;

    private Boolean notificationsEnabled;

    public String getMpin() {
        return mpin;
    }

    public void setMpin(String mpin) {
        this.mpin = mpin;
    }

    public Boolean getNotificationsEnabled() {
        return notificationsEnabled;
    }

    public void setNotificationsEnabled(Boolean notificationsEnabled) {
        this.notificationsEnabled = notificationsEnabled;
    }
}
