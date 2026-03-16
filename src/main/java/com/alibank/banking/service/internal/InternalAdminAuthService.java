package com.alibank.banking.service.internal;

import com.alibank.banking.dto.internal.AdminLoginRequest;
import com.alibank.banking.dto.internal.AuthInitResponse;
import com.alibank.banking.dto.internal.AuthSuccessResponse;
import com.alibank.banking.dto.internal.OtpVerifyRequest;
import com.alibank.banking.entity.AdminUser;
import com.alibank.banking.exception.BadRequestException;
import com.alibank.banking.repository.AdminUserRepository;
import com.alibank.banking.security.InternalJwtService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class InternalAdminAuthService {

    private final AdminUserRepository adminUserRepository;
    private final PasswordEncoder passwordEncoder;
    private final InternalJwtService internalJwtService;
    private final InternalAuditService auditService;
    private final int maxFailedAttempts;
    private final int lockMinutes;

    public InternalAdminAuthService(AdminUserRepository adminUserRepository,
                                    PasswordEncoder passwordEncoder,
                                    InternalJwtService internalJwtService,
                                    InternalAuditService auditService,
                                    @Value("${app.internal.admin.max-failed-attempts:3}") int maxFailedAttempts,
                                    @Value("${app.internal.admin.lock-minutes:15}") int lockMinutes) {
        this.adminUserRepository = adminUserRepository;
        this.passwordEncoder = passwordEncoder;
        this.internalJwtService = internalJwtService;
        this.auditService = auditService;
        this.maxFailedAttempts = maxFailedAttempts;
        this.lockMinutes = lockMinutes;
    }

    @Transactional
    public AuthInitResponse login(AdminLoginRequest request) {
        AdminUser adminUser = adminUserRepository.findByAdminId(request.getAdminId())
                .orElseThrow(() -> new BadRequestException("Invalid credentials"));

        if (!adminUser.isActive()) {
            throw new BadRequestException("User is disabled");
        }

        if (adminUser.getLockedUntil() != null && adminUser.getLockedUntil().isAfter(LocalDateTime.now())) {
            throw new BadRequestException("Account is temporarily locked. Try again later");
        }

        if (!passwordEncoder.matches(request.getPassword(), adminUser.getPassword())) {
            int failed = adminUser.getFailedAttempts() + 1;
            adminUser.setFailedAttempts(failed);
            if (failed >= maxFailedAttempts) {
                adminUser.setLockedUntil(LocalDateTime.now().plusMinutes(lockMinutes));
            }
            adminUserRepository.save(adminUser);
            auditService.log(request.getAdminId(), "LOGIN_FAILED", "ADMIN_USER", String.valueOf(adminUser.getId()), "Invalid password");
            throw new BadRequestException("Invalid credentials");
        }

        String otp = String.valueOf(100000 + new SecureRandom().nextInt(900000));
        String otpSession = UUID.randomUUID().toString();
        adminUser.setOtpCode(otp);
        adminUser.setOtpSessionToken(otpSession);
        adminUser.setOtpExpiry(LocalDateTime.now().plusMinutes(5));
        adminUserRepository.save(adminUser);

        AuthInitResponse response = new AuthInitResponse();
        response.setMessage("OTP sent successfully");
        response.setOtpSessionToken(otpSession);
        response.setOtpHint("Use OTP: " + otp);
        return response;
    }

    @Transactional
    public AuthSuccessResponse verifyOtp(OtpVerifyRequest request) {
        AdminUser adminUser = adminUserRepository.findByAdminId(request.getAdminId())
                .orElseThrow(() -> new BadRequestException("Invalid credentials"));

        if (!request.getOtpSessionToken().equals(adminUser.getOtpSessionToken())) {
            throw new BadRequestException("Invalid OTP session");
        }
        if (adminUser.getOtpExpiry() == null || adminUser.getOtpExpiry().isBefore(LocalDateTime.now())) {
            throw new BadRequestException("OTP expired");
        }
        if (!request.getOtp().equals(adminUser.getOtpCode())) {
            throw new BadRequestException("Invalid OTP");
        }

        adminUser.setFailedAttempts(0);
        adminUser.setLockedUntil(null);
        adminUser.setOtpCode(null);
        adminUser.setOtpExpiry(null);
        adminUser.setOtpSessionToken(null);
        adminUserRepository.save(adminUser);

        String role = adminUser.getRole().getName().name();
        String token = internalJwtService.generateToken(adminUser.getAdminId(), role);
        auditService.log(adminUser.getAdminId(), "LOGIN_SUCCESS", "ADMIN_USER", String.valueOf(adminUser.getId()), "2FA verified");

        AuthSuccessResponse response = new AuthSuccessResponse();
        response.setToken(token);
        response.setAdminId(adminUser.getAdminId());
        response.setRole(role);
        return response;
    }
}
