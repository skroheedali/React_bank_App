package com.alibank.banking.controller.api;

import com.alibank.banking.dto.AccountResponse;
import com.alibank.banking.dto.ApiResponse;
import com.alibank.banking.dto.BeneficiaryRequest;
import com.alibank.banking.dto.BeneficiaryResponse;
import com.alibank.banking.dto.CardResponse;
import com.alibank.banking.dto.ChangePasswordRequest;
import com.alibank.banking.dto.LoanApplyRequest;
import com.alibank.banking.dto.LoanHistoryResponse;
import com.alibank.banking.dto.LoanResponse;
import com.alibank.banking.dto.ProfileResponse;
import com.alibank.banking.dto.TransactionResponse;
import com.alibank.banking.dto.TransferRequest;
import com.alibank.banking.dto.UpdateProfileRequest;
import com.alibank.banking.dto.UpdateSettingsRequest;
import com.alibank.banking.service.CustomerService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/customer")
public class CustomerApiController {

    private final CustomerService customerService;

    public CustomerApiController(CustomerService customerService) {
        this.customerService = customerService;
    }

    @PostMapping("/transfer")
    public ResponseEntity<ApiResponse> transfer(@Valid @RequestBody TransferRequest request,
                                                Authentication authentication,
                                                HttpServletRequest httpServletRequest) {
        customerService.transfer(authentication.getName(), request, httpServletRequest);
        return ResponseEntity.ok(new ApiResponse("Transfer completed successfully"));
    }

    @GetMapping("/account")
    public ResponseEntity<AccountResponse> getAccount(Authentication authentication) {
        return ResponseEntity.ok(customerService.getAccount(authentication.getName()));
    }

    @GetMapping("/transactions")
    public ResponseEntity<List<TransactionResponse>> getTransactions(Authentication authentication,
                                                                     @RequestParam(required = false) String fromDate,
                                                                     @RequestParam(required = false) String toDate,
                                                                     @RequestParam(required = false) String type,
                                                                     @RequestParam(required = false) String status) {
        return ResponseEntity.ok(customerService.getTransactions(authentication.getName(), fromDate, toDate, type, status));
    }

    @GetMapping(value = "/transactions/export", produces = "text/csv")
    public ResponseEntity<String> exportTransactions(Authentication authentication,
                                                     @RequestParam(required = false) String fromDate,
                                                     @RequestParam(required = false) String toDate,
                                                     @RequestParam(required = false) String type,
                                                     @RequestParam(required = false) String status) {
        String csv = customerService.exportTransactionsCsv(authentication.getName(), fromDate, toDate, type, status);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=statement.csv")
                .body(csv);
    }

    @GetMapping("/beneficiaries")
    public ResponseEntity<List<BeneficiaryResponse>> getBeneficiaries(Authentication authentication) {
        return ResponseEntity.ok(customerService.getBeneficiaries(authentication.getName()));
    }

    @PostMapping("/beneficiaries")
    public ResponseEntity<BeneficiaryResponse> addBeneficiary(Authentication authentication,
                                                              @Valid @RequestBody BeneficiaryRequest request) {
        return ResponseEntity.ok(customerService.addBeneficiary(authentication.getName(), request));
    }

    @GetMapping("/profile")
    public ResponseEntity<ProfileResponse> getProfile(Authentication authentication) {
        return ResponseEntity.ok(customerService.getProfile(authentication.getName()));
    }

    @PutMapping("/profile")
    public ResponseEntity<ProfileResponse> updateProfile(Authentication authentication,
                                                         @Valid @RequestBody UpdateProfileRequest request) {
        return ResponseEntity.ok(customerService.updateProfile(authentication.getName(), request));
    }

    @PostMapping("/change-password")
    public ResponseEntity<ApiResponse> changePassword(Authentication authentication,
                                                      @Valid @RequestBody ChangePasswordRequest request) {
        customerService.changePassword(authentication.getName(), request);
        return ResponseEntity.ok(new ApiResponse("Password changed successfully"));
    }

    @PutMapping("/settings")
    public ResponseEntity<ProfileResponse> updateSettings(Authentication authentication,
                                                          @Valid @RequestBody UpdateSettingsRequest request) {
        return ResponseEntity.ok(customerService.updateSettings(authentication.getName(), request));
    }

    @GetMapping("/card")
    public ResponseEntity<CardResponse> getCard(Authentication authentication) {
        return ResponseEntity.ok(customerService.getCard(authentication.getName()));
    }

    @PostMapping("/card/toggle-block")
    public ResponseEntity<CardResponse> toggleCardBlock(Authentication authentication) {
        return ResponseEntity.ok(customerService.toggleCardBlock(authentication.getName()));
    }

    @PostMapping("/card/request")
    public ResponseEntity<ApiResponse> requestCard(Authentication authentication,
                                                   @RequestParam(defaultValue = "CREDIT") String cardType) {
        customerService.requestCard(authentication.getName(), cardType);
        return ResponseEntity.ok(new ApiResponse("Card request submitted successfully"));
    }

    @GetMapping("/loan")
    public ResponseEntity<LoanResponse> getLoan(Authentication authentication) {
        return ResponseEntity.ok(customerService.getLoan(authentication.getName()));
    }

    @GetMapping("/loans")
    public ResponseEntity<List<LoanHistoryResponse>> getLoans(Authentication authentication) {
        return ResponseEntity.ok(customerService.getLoanHistory(authentication.getName()));
    }

    @PostMapping("/loan/apply")
    public ResponseEntity<LoanResponse> applyLoan(Authentication authentication,
                                                  @Valid @RequestBody LoanApplyRequest request) {
        return ResponseEntity.ok(customerService.applyLoan(authentication.getName(), request));
    }
}
