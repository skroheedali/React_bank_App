package com.alibank.banking.controller.api;

import com.alibank.banking.dto.ApiLoanApplyRequest;
import com.alibank.banking.dto.ApiLoanManagementResponse;
import com.alibank.banking.dto.LoanApplyRequest;
import com.alibank.banking.entity.LoanApplication;
import com.alibank.banking.service.CustomerService;
import com.alibank.banking.service.internal.InternalAdminService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class LoanWorkflowApiController {

    private final CustomerService customerService;
    private final InternalAdminService internalAdminService;

    public LoanWorkflowApiController(CustomerService customerService,
                                     InternalAdminService internalAdminService) {
        this.customerService = customerService;
        this.internalAdminService = internalAdminService;
    }

    @PostMapping("/loans/apply")
    public ResponseEntity<Map<String, String>> applyLoan(@Valid @RequestBody ApiLoanApplyRequest request,
                                                          Authentication authentication) {
        LoanApplyRequest payload = new LoanApplyRequest();
        payload.setCustomerId(request.getCustomerId());
        payload.setLoanType(request.getLoanType());
        payload.setAmount(request.getAmount());
        payload.setLoanDurationMonths(request.getDuration());
        payload.setIncome(BigDecimal.ZERO);
        payload.setPurpose("Loan Application via API");

        customerService.applyLoan(authentication.getName(), payload);

        return ResponseEntity.ok(Map.of(
                "message", "Loan application submitted successfully",
                "status", "Pending"
        ));
    }

    @GetMapping("/admin/loans")
    public ResponseEntity<List<ApiLoanManagementResponse>> adminLoans(@RequestParam(required = false) String status,
                                                                       @RequestParam(required = false) Long customerId) {
        List<ApiLoanManagementResponse> response = internalAdminService.listLoans(status, customerId)
                .stream()
                .map(this::mapLoan)
                .toList();
        return ResponseEntity.ok(response);
    }

    @PatchMapping("/admin/loan/{id}/approve")
    public ResponseEntity<Map<String, String>> approveLoan(@PathVariable Long id,
                                                            @RequestParam(required = false, defaultValue = "10.50") BigDecimal interestRate) {
        internalAdminService.reviewLoan(id, true, interestRate, "ADMIN_API");
        return ResponseEntity.ok(Map.of("message", "Loan approved", "status", "Approved"));
    }

    @PatchMapping("/admin/loan/{id}/decline")
    public ResponseEntity<Map<String, String>> declineLoan(@PathVariable Long id) {
        internalAdminService.reviewLoan(id, false, BigDecimal.ZERO, "ADMIN_API");
        return ResponseEntity.ok(Map.of(
                "message", "Loan declined and customer notified",
                "status", "Declined",
                "notification", "Your loan request was declined."
        ));
    }

    private ApiLoanManagementResponse mapLoan(LoanApplication loan) {
        ApiLoanManagementResponse dto = new ApiLoanManagementResponse();
        dto.setId("LN" + loan.getId());
        dto.setCustomerId(loan.getRequestedCustomerId() == null || loan.getRequestedCustomerId().isBlank()
                ? "CUST" + loan.getCustomer().getId()
                : loan.getRequestedCustomerId());
        dto.setLoanType(loan.getLoanType());
        dto.setAmount(loan.getAmount());
        dto.setStatus(normalizeStatus(loan.getStatus().name()));
        return dto;
    }

    private String normalizeStatus(String status) {
        return switch (status) {
            case "REJECTED" -> "Declined";
            case "APPROVED", "ACTIVE" -> "Approved";
            default -> "Pending";
        };
    }
}
