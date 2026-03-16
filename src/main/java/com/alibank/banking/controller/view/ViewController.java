package com.alibank.banking.controller.view;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class ViewController {

    @GetMapping("/")
    public String home(Authentication authentication) {
        if (authentication != null && authentication.isAuthenticated() && !"anonymousUser".equals(authentication.getName())) {
            boolean admin = authentication.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
            return admin ? "redirect:/admin/dashboard" : "redirect:/customer/dashboard";
        }
        return "index";
    }

    @GetMapping("/admin/login")
    public String adminLogin() {
        return "admin-login";
    }

    @GetMapping("/customer/login")
    public String customerLogin() {
        return "customer-login";
    }

    @GetMapping("/admin/dashboard")
    public String adminDashboard() {
        return "admin-dashboard";
    }

    @GetMapping("/customer/dashboard")
    public String customerDashboard() {
        return "customer-dashboard";
    }

    @GetMapping("/internal/admin-login")
    public String internalAdminLogin() {
        return "internal-admin-login";
    }

    @GetMapping("/internal/admin-dashboard")
    public String internalAdminDashboard() {
        return "internal-admin-dashboard";
    }
}
