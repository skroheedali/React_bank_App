package com.alibank.banking.controller.api;

import com.alibank.banking.dto.CreateCustomerRequest;
import com.alibank.banking.dto.CustomerResponse;
import com.alibank.banking.dto.TransactionResponse;
import com.alibank.banking.dto.internal.AdminCustomerRequest;
import com.alibank.banking.entity.CardRequest;
import com.alibank.banking.entity.LoanApplication;
import com.alibank.banking.entity.ManagerAlert;
import com.alibank.banking.service.AdminService;
import com.alibank.banking.service.internal.InternalAdminService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.GetMapping;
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
@RequestMapping("/admin")
public class AdminApiController {

    private final AdminService adminService;
    private final InternalAdminService internalAdminService;

    public AdminApiController(AdminService adminService, InternalAdminService internalAdminService) {
        this.adminService = adminService;
        this.internalAdminService = internalAdminService;
    }

    @PostMapping("/create-customer")
    public ResponseEntity<CustomerResponse> createCustomer(@Valid @RequestBody CreateCustomerRequest request) {
        return new ResponseEntity<>(adminService.createCustomer(request), HttpStatus.CREATED);
    }

    @GetMapping("/customers")
    public ResponseEntity<List<CustomerResponse>> getCustomers(@RequestParam(required = false) String q) {
        return ResponseEntity.ok(adminService.getAllCustomers(q));
    }

    @GetMapping("/transactions")
    public ResponseEntity<List<TransactionResponse>> getTransactions(@RequestParam(required = false) String q) {
        return ResponseEntity.ok(adminService.getAllTransactions(q));
    }

    @GetMapping("/manager/overview")
    public ResponseEntity<?> managerOverview() {
        return ResponseEntity.ok(internalAdminService.getOverview());
    }

    @PostMapping("/manager/customers")
    public ResponseEntity<Map<String, Object>> managerCreateCustomer(@Valid @RequestBody AdminCustomerRequest request) {
        return ResponseEntity.ok(internalAdminService.createCustomer(request, "ADMIN_PORTAL"));
    }

    @GetMapping("/manager/customers")
    public ResponseEntity<List<Map<String, Object>>> managerCustomers(@RequestParam(required = false) String q) {
        return ResponseEntity.ok(internalAdminService.listCustomers(q));
    }

    @PostMapping("/manager/customers/{id}/freeze")
    public ResponseEntity<Map<String, String>> managerFreezeCustomer(@PathVariable Long id,
                                                                      @RequestParam boolean freeze) {
        internalAdminService.freezeCustomer(id, freeze, "ADMIN_PORTAL");
        return ResponseEntity.ok(Map.of("message", freeze ? "Account frozen" : "Account unfrozen"));
    }

    @PostMapping("/manager/customers/{id}/block")
    public ResponseEntity<Map<String, Object>> managerBlockCustomer(@PathVariable Long id,
                                                                     @RequestParam boolean blocked) {
        return ResponseEntity.ok(internalAdminService.blockCustomer(id, blocked, "ADMIN_PORTAL"));
    }

    @PostMapping("/manager/customers/{id}/close")
    public ResponseEntity<Map<String, Object>> managerCloseCustomer(@PathVariable Long id) {
        return ResponseEntity.ok(internalAdminService.closeCustomer(id, "ADMIN_PORTAL"));
    }

    @PostMapping("/manager/customers/{id}/reset-credentials")
    public ResponseEntity<Map<String, String>> managerResetCredentials(@PathVariable Long id) {
        return ResponseEntity.ok(internalAdminService.resetCustomerCredentials(id, "ADMIN_PORTAL"));
    }

    @PostMapping("/manager/accounts")
    public ResponseEntity<Map<String, Object>> managerCreateAccount(@RequestParam Long customerId,
                                                                     @RequestParam String accountType,
                                                                     @RequestParam(defaultValue = "0") BigDecimal initialDeposit) {
        return ResponseEntity.ok(internalAdminService.createAccount(customerId, accountType, initialDeposit, "ADMIN_PORTAL"));
    }

    @GetMapping("/manager/accounts")
    public ResponseEntity<List<Map<String, Object>>> managerAccounts(@RequestParam(required = false) Long customerId) {
        return ResponseEntity.ok(internalAdminService.listAccounts(customerId));
    }

    @PutMapping("/manager/accounts/{id}")
    public ResponseEntity<Map<String, Object>> managerUpdateAccount(@PathVariable Long id,
                                                                     @RequestBody Map<String, String> payload) {
        return ResponseEntity.ok(internalAdminService.updateAccount(id, payload, "ADMIN_PORTAL"));
    }

    @GetMapping("/manager/transactions")
    public ResponseEntity<List<Map<String, Object>>> managerTransactions(@RequestParam(required = false) String fromDate,
                                                                          @RequestParam(required = false) String toDate,
                                                                          @RequestParam(required = false) String status,
                                                                          @RequestParam(required = false) Long customerId,
                                                                          @RequestParam(required = false) BigDecimal minAmount,
                                                                          @RequestParam(required = false) BigDecimal maxAmount) {
        return ResponseEntity.ok(internalAdminService.listTransactions(fromDate, toDate, status, customerId, minAmount, maxAmount));
    }

    @PostMapping("/manager/transactions/{id}/suspicious")
    public ResponseEntity<Map<String, String>> managerMarkSuspicious(@PathVariable Long id,
                                                                      @RequestParam boolean suspicious) {
        internalAdminService.markSuspicious(id, suspicious, "ADMIN_PORTAL");
        return ResponseEntity.ok(Map.of("message", "Updated suspicious flag"));
    }

    @PostMapping("/manager/transactions/{id}/block")
    public ResponseEntity<Map<String, Object>> managerBlockTransaction(@PathVariable Long id) {
        return ResponseEntity.ok(internalAdminService.blockTransaction(id, "ADMIN_PORTAL"));
    }

    @PostMapping("/manager/transactions/{id}/reverse")
    public ResponseEntity<Map<String, Object>> managerReverseTransaction(@PathVariable Long id) {
        return ResponseEntity.ok(internalAdminService.reverseTransaction(id, "ADMIN_PORTAL"));
    }

    @GetMapping("/manager/loans")
    public ResponseEntity<List<LoanApplication>> managerLoans(@RequestParam(required = false) String status,
                                                               @RequestParam(required = false) Long customerId) {
        return ResponseEntity.ok(internalAdminService.listLoans(status, customerId));
    }

    @PostMapping("/manager/loans/{id}/review")
    public ResponseEntity<LoanApplication> managerReviewLoan(@PathVariable Long id,
                                                              @RequestParam boolean approve,
                                                              @RequestParam(required = false, defaultValue = "10.50") BigDecimal interestRate) {
        return ResponseEntity.ok(internalAdminService.reviewLoan(id, approve, interestRate, "ADMIN_PORTAL"));
    }

    @GetMapping("/manager/loans/{id}/emi-schedule")
    public ResponseEntity<List<Map<String, Object>>> managerEmiSchedule(@PathVariable Long id,
                                                                         @RequestParam(defaultValue = "12") int tenureMonths) {
        return ResponseEntity.ok(internalAdminService.generateEmiSchedule(id, tenureMonths));
    }

    @GetMapping("/manager/cards")
    public ResponseEntity<List<CardRequest>> managerCards(@RequestParam(required = false) String status) {
        return ResponseEntity.ok(internalAdminService.listCards(status));
    }

    @GetMapping("/manager/reports/summary")
    public ResponseEntity<Map<String, Object>> managerReportSummary() {
        return ResponseEntity.ok(internalAdminService.reportSummary());
    }

    @GetMapping(value = "/manager/reports/transactions", produces = "text/csv")
    public ResponseEntity<String> managerExportTransactions() {
        return ResponseEntity.ok(internalAdminService.exportTransactionsCsv());
    }

    @GetMapping(value = "/manager/reports/customers", produces = "text/csv")
    public ResponseEntity<String> managerExportCustomers() {
        return ResponseEntity.ok(internalAdminService.exportCustomersCsv());
    }

    @GetMapping("/manager/alerts")
    public ResponseEntity<List<ManagerAlert>> managerAlerts(@RequestParam(defaultValue = "true") boolean unresolvedOnly) {
        return ResponseEntity.ok(internalAdminService.listAlerts(unresolvedOnly));
    }

    @PostMapping("/manager/alerts/{id}/resolve")
    public ResponseEntity<Map<String, Object>> managerResolveAlert(@PathVariable Long id) {
        return ResponseEntity.ok(internalAdminService.resolveAlert(id, "ADMIN_PORTAL"));
    }
}
