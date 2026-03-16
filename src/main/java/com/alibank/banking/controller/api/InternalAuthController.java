package com.alibank.banking.controller.api;

import com.alibank.banking.dto.internal.AdminLoginRequest;
import com.alibank.banking.dto.internal.AuthInitResponse;
import com.alibank.banking.dto.internal.AuthSuccessResponse;
import com.alibank.banking.dto.internal.OtpVerifyRequest;
import com.alibank.banking.service.internal.InternalAdminAuthService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/internal/api/auth")
public class InternalAuthController {

    private final InternalAdminAuthService internalAdminAuthService;

    public InternalAuthController(InternalAdminAuthService internalAdminAuthService) {
        this.internalAdminAuthService = internalAdminAuthService;
    }

    @PostMapping("/login")
    public ResponseEntity<AuthInitResponse> login(@Valid @RequestBody AdminLoginRequest request) {
        return ResponseEntity.ok(internalAdminAuthService.login(request));
    }

    @PostMapping("/verify-otp")
    public ResponseEntity<AuthSuccessResponse> verifyOtp(@Valid @RequestBody OtpVerifyRequest request) {
        return ResponseEntity.ok(internalAdminAuthService.verifyOtp(request));
    }
}
