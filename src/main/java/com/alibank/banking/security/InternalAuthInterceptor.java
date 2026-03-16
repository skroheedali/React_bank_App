package com.alibank.banking.security;

import com.alibank.banking.enums.AdminRoleName;
import com.alibank.banking.exception.BadRequestException;
import io.jsonwebtoken.Claims;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class InternalAuthInterceptor implements HandlerInterceptor {

    public static final String CONTEXT_KEY = "INTERNAL_AUTH_CONTEXT";

    private final InternalJwtService jwtService;

    public InternalAuthInterceptor(InternalJwtService jwtService) {
        this.jwtService = jwtService;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        String authHeader = request.getHeader("Authorization");
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            throw new BadRequestException("Missing Authorization header");
        }

        String token = authHeader.substring(7);
        Claims claims = jwtService.parse(token);
        String adminId = claims.getSubject();
        String role = String.valueOf(claims.get("role"));
        request.setAttribute(CONTEXT_KEY, new InternalAuthContext(adminId, AdminRoleName.valueOf(role)));
        return true;
    }
}
