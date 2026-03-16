package com.alibank.banking.controller.api;

import com.alibank.banking.dto.internal.AdminCustomerRequest;
import com.alibank.banking.dto.internal.AdminStaffRequest;
import com.alibank.banking.dto.internal.OverviewResponse;
import com.alibank.banking.entity.CardRequest;
import com.alibank.banking.entity.LoanApplication;
import com.alibank.banking.entity.ManagerAlert;
import com.alibank.banking.entity.SystemSetting;
import com.alibank.banking.enums.AdminRoleName;
import com.alibank.banking.security.InternalAuthContext;
import com.alibank.banking.service.internal.InternalAdminService;
import com.alibank.banking.service.internal.InternalAuditService;
import com.alibank.banking.service.internal.InternalAuthorizationService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/internal/api/admin")
public class InternalAdminController {

    private final InternalAdminService internalAdminService;
    private final InternalAuthorizationService authorizationService;
    private final InternalAuditService auditService;

    public InternalAdminController(InternalAdminService internalAdminService,
                                   InternalAuthorizationService authorizationService,
                                   InternalAuditService auditService) {
        this.internalAdminService = internalAdminService;
        this.authorizationService = authorizationService;
        this.auditService = auditService;
    }

    @GetMapping("/overview")
    public ResponseEntity<OverviewResponse> overview(HttpServletRequest request) {
        authorizationService.require(request, AdminRoleName.SUPER_ADMIN, AdminRoleName.MANAGER, AdminRoleName.AUDITOR);
        return ResponseEntity.ok(internalAdminService.getOverview());
    }

    @PostMapping("/customers")
    public ResponseEntity<Map<String, Object>> createCustomer(@Valid @RequestBody AdminCustomerRequest request,
                                                               HttpServletRequest httpRequest) {
        InternalAuthContext context = authorizationService.require(httpRequest, AdminRoleName.SUPER_ADMIN, AdminRoleName.MANAGER);
        return ResponseEntity.ok(internalAdminService.createCustomer(request, context.getAdminId()));
    }

    @GetMapping("/customers")
    public ResponseEntity<List<Map<String, Object>>> customers(@RequestParam(required = false) String q,
                                                                HttpServletRequest request) {
        authorizationService.require(request, AdminRoleName.SUPER_ADMIN, AdminRoleName.MANAGER, AdminRoleName.AUDITOR);
        return ResponseEntity.ok(internalAdminService.listCustomers(q));
    }

    @GetMapping("/customers/{id}")
    public ResponseEntity<Map<String, Object>> customerProfile(@PathVariable Long id, HttpServletRequest request) {
        authorizationService.require(request, AdminRoleName.SUPER_ADMIN, AdminRoleName.MANAGER, AdminRoleName.AUDITOR);
        return ResponseEntity.ok(internalAdminService.customerProfile(id));
    }

    @PutMapping("/customers/{id}")
    public ResponseEntity<Map<String, Object>> updateCustomer(@PathVariable Long id,
                                                               @RequestBody Map<String, String> payload,
                                                               HttpServletRequest request) {
        InternalAuthContext context = authorizationService.require(request, AdminRoleName.SUPER_ADMIN, AdminRoleName.MANAGER);
        return ResponseEntity.ok(internalAdminService.updateCustomer(id, payload, context.getAdminId()));
    }

    @PostMapping("/customers/{id}/freeze")
    public ResponseEntity<Map<String, String>> freezeCustomer(@PathVariable Long id,
                                                               @RequestParam boolean freeze,
                                                               HttpServletRequest request) {
        InternalAuthContext context = authorizationService.require(request, AdminRoleName.SUPER_ADMIN, AdminRoleName.MANAGER);
        internalAdminService.freezeCustomer(id, freeze, context.getAdminId());
        return ResponseEntity.ok(Map.of("message", freeze ? "Account frozen" : "Account unfrozen"));
    }

    @PostMapping("/customers/{id}/block")
    public ResponseEntity<Map<String, Object>> blockCustomer(@PathVariable Long id,
                                                              @RequestParam boolean blocked,
                                                              HttpServletRequest request) {
        InternalAuthContext context = authorizationService.require(request, AdminRoleName.SUPER_ADMIN, AdminRoleName.MANAGER);
        return ResponseEntity.ok(internalAdminService.blockCustomer(id, blocked, context.getAdminId()));
    }

    @PostMapping("/customers/{id}/active")
    public ResponseEntity<Map<String, Object>> activeCustomer(@PathVariable Long id,
                                                               @RequestParam boolean active,
                                                               HttpServletRequest request) {
        InternalAuthContext context = authorizationService.require(request, AdminRoleName.SUPER_ADMIN, AdminRoleName.MANAGER);
        return ResponseEntity.ok(internalAdminService.deactivateCustomer(id, active, context.getAdminId()));
    }

    @PostMapping("/customers/{id}/reset-credentials")
    public ResponseEntity<Map<String, String>> resetCredentials(@PathVariable Long id, HttpServletRequest request) {
        InternalAuthContext context = authorizationService.require(request, AdminRoleName.SUPER_ADMIN, AdminRoleName.MANAGER);
        return ResponseEntity.ok(internalAdminService.resetCustomerCredentials(id, context.getAdminId()));
    }

    @PostMapping("/customers/{id}/close")
    public ResponseEntity<Map<String, Object>> closeCustomer(@PathVariable Long id, HttpServletRequest request) {
        InternalAuthContext context = authorizationService.require(request, AdminRoleName.SUPER_ADMIN, AdminRoleName.MANAGER);
        return ResponseEntity.ok(internalAdminService.closeCustomer(id, context.getAdminId()));
    }

    @DeleteMapping("/customers/{id}")
    public ResponseEntity<Map<String, String>> deleteCustomer(@PathVariable Long id, HttpServletRequest request) {
        InternalAuthContext context = authorizationService.require(request, AdminRoleName.SUPER_ADMIN);
        internalAdminService.deleteCustomer(id, context.getAdminId());
        return ResponseEntity.ok(Map.of("message", "Customer deleted"));
    }

    @PostMapping("/accounts")
    public ResponseEntity<Map<String, Object>> createAccount(@RequestParam Long customerId,
                                                              @RequestParam String accountType,
                                                              @RequestParam(defaultValue = "0") BigDecimal initialDeposit,
                                                              HttpServletRequest request) {
        InternalAuthContext context = authorizationService.require(request, AdminRoleName.SUPER_ADMIN, AdminRoleName.MANAGER);
        return ResponseEntity.ok(internalAdminService.createAccount(customerId, accountType, initialDeposit, context.getAdminId()));
    }

    @GetMapping("/accounts")
    public ResponseEntity<List<Map<String, Object>>> accounts(@RequestParam(required = false) Long customerId,
                                                               HttpServletRequest request) {
        authorizationService.require(request, AdminRoleName.SUPER_ADMIN, AdminRoleName.MANAGER, AdminRoleName.AUDITOR);
        return ResponseEntity.ok(internalAdminService.listAccounts(customerId));
    }

    @PutMapping("/accounts/{id}")
    public ResponseEntity<Map<String, Object>> updateAccount(@PathVariable Long id,
                                                              @RequestBody Map<String, String> payload,
                                                              HttpServletRequest request) {
        InternalAuthContext context = authorizationService.require(request, AdminRoleName.SUPER_ADMIN, AdminRoleName.MANAGER);
        return ResponseEntity.ok(internalAdminService.updateAccount(id, payload, context.getAdminId()));
    }

    @GetMapping("/transactions")
    public ResponseEntity<List<Map<String, Object>>> transactions(@RequestParam(required = false) String fromDate,
                                                                   @RequestParam(required = false) String toDate,
                                                                   @RequestParam(required = false) String status,
                                                                   @RequestParam(required = false) Long customerId,
                                                                   @RequestParam(required = false) BigDecimal minAmount,
                                                                   @RequestParam(required = false) BigDecimal maxAmount,
                                                                   HttpServletRequest request) {
        authorizationService.require(request, AdminRoleName.SUPER_ADMIN, AdminRoleName.MANAGER, AdminRoleName.AUDITOR);
        return ResponseEntity.ok(internalAdminService.listTransactions(fromDate, toDate, status, customerId, minAmount, maxAmount));
    }

    @PostMapping("/transactions/{id}/suspicious")
    public ResponseEntity<Map<String, String>> suspicious(@PathVariable Long id,
                                                           @RequestParam boolean suspicious,
                                                           HttpServletRequest request) {
        InternalAuthContext context = authorizationService.require(request, AdminRoleName.SUPER_ADMIN, AdminRoleName.MANAGER);
        internalAdminService.markSuspicious(id, suspicious, context.getAdminId());
        return ResponseEntity.ok(Map.of("message", "Updated suspicious flag"));
    }

    @PostMapping("/transactions/{id}/block")
    public ResponseEntity<Map<String, Object>> blockTransaction(@PathVariable Long id, HttpServletRequest request) {
        InternalAuthContext context = authorizationService.require(request, AdminRoleName.SUPER_ADMIN, AdminRoleName.MANAGER);
        return ResponseEntity.ok(internalAdminService.blockTransaction(id, context.getAdminId()));
    }

    @PostMapping("/transactions/{id}/reverse")
    public ResponseEntity<Map<String, Object>> reverse(@PathVariable Long id, HttpServletRequest request) {
        InternalAuthContext context = authorizationService.require(request, AdminRoleName.SUPER_ADMIN, AdminRoleName.MANAGER);
        return ResponseEntity.ok(internalAdminService.reverseTransaction(id, context.getAdminId()));
    }

    @GetMapping("/loans")
    public ResponseEntity<List<LoanApplication>> loans(@RequestParam(required = false) String status,
                                                        HttpServletRequest request) {
        authorizationService.require(request, AdminRoleName.SUPER_ADMIN, AdminRoleName.MANAGER, AdminRoleName.AUDITOR);
        return ResponseEntity.ok(internalAdminService.listLoans(status));
    }

    @PostMapping("/loans/{id}/review")
    public ResponseEntity<LoanApplication> reviewLoan(@PathVariable Long id,
                                                       @RequestParam boolean approve,
                                                       @RequestParam(required = false, defaultValue = "10.50") BigDecimal interestRate,
                                                       HttpServletRequest request) {
        InternalAuthContext context = authorizationService.require(request, AdminRoleName.SUPER_ADMIN, AdminRoleName.MANAGER);
        return ResponseEntity.ok(internalAdminService.reviewLoan(id, approve, interestRate, context.getAdminId()));
    }

    @GetMapping("/loans/{id}/emi-schedule")
    public ResponseEntity<List<Map<String, Object>>> emiSchedule(@PathVariable Long id,
                                                                  @RequestParam(defaultValue = "12") int tenureMonths,
                                                                  HttpServletRequest request) {
        authorizationService.require(request, AdminRoleName.SUPER_ADMIN, AdminRoleName.MANAGER, AdminRoleName.AUDITOR);
        return ResponseEntity.ok(internalAdminService.generateEmiSchedule(id, tenureMonths));
    }

    @GetMapping("/cards")
    public ResponseEntity<List<CardRequest>> cards(@RequestParam(required = false) String status,
                                                    HttpServletRequest request) {
        authorizationService.require(request, AdminRoleName.SUPER_ADMIN, AdminRoleName.MANAGER, AdminRoleName.AUDITOR);
        return ResponseEntity.ok(internalAdminService.listCards(status));
    }

    @PostMapping("/cards/{id}/review")
    public ResponseEntity<CardRequest> reviewCard(@PathVariable Long id,
                                                   @RequestParam boolean approve,
                                                   HttpServletRequest request) {
        InternalAuthContext context = authorizationService.require(request, AdminRoleName.SUPER_ADMIN, AdminRoleName.MANAGER);
        return ResponseEntity.ok(internalAdminService.reviewCard(id, approve, context.getAdminId()));
    }

    @GetMapping(value = "/reports/transactions", produces = "text/csv")
    public ResponseEntity<String> exportTransactions(HttpServletRequest request) {
        authorizationService.require(request, AdminRoleName.SUPER_ADMIN, AdminRoleName.MANAGER, AdminRoleName.AUDITOR);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=transactions-report.csv")
                .body(internalAdminService.exportTransactionsCsv());
    }

    @GetMapping(value = "/reports/customers", produces = "text/csv")
    public ResponseEntity<String> exportCustomers(HttpServletRequest request) {
        authorizationService.require(request, AdminRoleName.SUPER_ADMIN, AdminRoleName.MANAGER, AdminRoleName.AUDITOR);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=customers-report.csv")
                .body(internalAdminService.exportCustomersCsv());
    }

    @GetMapping("/reports/summary")
    public ResponseEntity<Map<String, Object>> reportSummary(HttpServletRequest request) {
        authorizationService.require(request, AdminRoleName.SUPER_ADMIN, AdminRoleName.MANAGER, AdminRoleName.AUDITOR);
        return ResponseEntity.ok(internalAdminService.reportSummary());
    }

    @GetMapping("/alerts")
    public ResponseEntity<List<ManagerAlert>> alerts(@RequestParam(defaultValue = "true") boolean unresolvedOnly,
                                                      HttpServletRequest request) {
        authorizationService.require(request, AdminRoleName.SUPER_ADMIN, AdminRoleName.MANAGER, AdminRoleName.AUDITOR);
        return ResponseEntity.ok(internalAdminService.listAlerts(unresolvedOnly));
    }

    @PostMapping("/alerts/{id}/resolve")
    public ResponseEntity<Map<String, Object>> resolveAlert(@PathVariable Long id, HttpServletRequest request) {
        InternalAuthContext context = authorizationService.require(request, AdminRoleName.SUPER_ADMIN, AdminRoleName.MANAGER);
        return ResponseEntity.ok(internalAdminService.resolveAlert(id, context.getAdminId()));
    }

    @GetMapping("/settings")
    public ResponseEntity<List<SystemSetting>> settings(HttpServletRequest request) {
        authorizationService.require(request, AdminRoleName.SUPER_ADMIN, AdminRoleName.MANAGER, AdminRoleName.AUDITOR);
        return ResponseEntity.ok(internalAdminService.listSettings());
    }

    @PostMapping("/settings")
    public ResponseEntity<Map<String, String>> saveSetting(@RequestBody Map<String, String> payload,
                                                            HttpServletRequest request) {
        InternalAuthContext context = authorizationService.require(request, AdminRoleName.SUPER_ADMIN);
        return ResponseEntity.ok(internalAdminService.saveSetting(payload.get("key"), payload.get("value"), context.getAdminId()));
    }

    @GetMapping("/audit-logs")
    public ResponseEntity<?> auditLogs(HttpServletRequest request) {
        authorizationService.require(request, AdminRoleName.SUPER_ADMIN, AdminRoleName.AUDITOR);
        return ResponseEntity.ok(auditService.getAll());
    }

    @PostMapping("/staff")
    public ResponseEntity<Map<String, Object>> createStaff(@Valid @RequestBody AdminStaffRequest request,
                                                            HttpServletRequest httpRequest) {
        InternalAuthContext context = authorizationService.require(httpRequest, AdminRoleName.SUPER_ADMIN);
        return ResponseEntity.ok(internalAdminService.createStaff(request, context.getAdminId()));
    }

    @GetMapping("/staff")
    public ResponseEntity<List<Map<String, Object>>> staff(HttpServletRequest request) {
        authorizationService.require(request, AdminRoleName.SUPER_ADMIN, AdminRoleName.AUDITOR);
        return ResponseEntity.ok(internalAdminService.listStaff());
    }

    @PostMapping("/staff/{id}/active")
    public ResponseEntity<Map<String, Object>> toggleStaff(@PathVariable Long id,
                                                            @RequestParam boolean active,
                                                            HttpServletRequest request) {
        InternalAuthContext context = authorizationService.require(request, AdminRoleName.SUPER_ADMIN);
        return ResponseEntity.ok(internalAdminService.toggleStaff(id, active, context.getAdminId()));
    }
}
