package com.alibank.banking.service.internal;

import com.alibank.banking.enums.AdminRoleName;
import com.alibank.banking.exception.BadRequestException;
import com.alibank.banking.security.InternalAuthContext;
import com.alibank.banking.security.InternalAuthInterceptor;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Service;

import java.util.Arrays;

@Service
public class InternalAuthorizationService {

    public InternalAuthContext context(HttpServletRequest request) {
        Object context = request.getAttribute(InternalAuthInterceptor.CONTEXT_KEY);
        if (context instanceof InternalAuthContext authContext) {
            return authContext;
        }
        throw new BadRequestException("Unauthorized request");
    }

    public InternalAuthContext require(HttpServletRequest request, AdminRoleName... roles) {
        InternalAuthContext authContext = context(request);
        boolean allowed = Arrays.stream(roles).anyMatch(role -> role == authContext.getRole());
        if (!allowed) {
            throw new BadRequestException("You do not have permission for this action");
        }
        return authContext;
    }
}
