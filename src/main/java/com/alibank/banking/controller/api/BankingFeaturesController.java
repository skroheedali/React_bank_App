package com.alibank.banking.controller.api;

import com.alibank.banking.dto.ApiResponse;
import com.alibank.banking.entity.Account;
import com.alibank.banking.entity.CreditCard;
import com.alibank.banking.entity.Customer;
import com.alibank.banking.entity.UpiProfile;
import com.alibank.banking.enums.CardType;
import com.alibank.banking.repository.AccountRepository;
import com.alibank.banking.repository.CreditCardRepository;
import com.alibank.banking.repository.CustomerRepository;
import com.alibank.banking.repository.UpiProfileRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.*;

@RestController
@RequestMapping("/api/features")
public class BankingFeaturesController {

    private final AccountRepository accountRepository;
    private final CustomerRepository customerRepository;
    private final UpiProfileRepository upiProfileRepository;
    private final CreditCardRepository creditCardRepository;

    public BankingFeaturesController(AccountRepository accountRepository, CustomerRepository customerRepository,
                                     UpiProfileRepository upiProfileRepository, CreditCardRepository creditCardRepository) {
        this.accountRepository = accountRepository;
        this.customerRepository = customerRepository;
        this.upiProfileRepository = upiProfileRepository;
        this.creditCardRepository = creditCardRepository;
    }

    // 1. Account Profile Module
    @GetMapping("/account/profile")
    public ResponseEntity<?> getAccountProfile(Authentication auth) {
        Customer customer = customerRepository.findByUserUsername(auth.getName())
                .orElseThrow(() -> new RuntimeException("Customer not found"));
        Account account = accountRepository.findByCustomerUserUsername(auth.getName())
                .orElse(null);
        if (account == null) {
            return ResponseEntity.badRequest().body(new ApiResponse("No active account"));
        }
        // Auto-set bank defaults for all customers
        boolean changed = false;
        if (!"Ali Bank".equals(account.getBankName())) {
            account.setBankName("Ali Bank");
            changed = true;
        }
        if (!"Hyderabad".equals(account.getBranchName())) {
            account.setBranchName("Hyderabad");
            changed = true;
        }
        // Generate unique IFSC: ALIBN + last 7 chars of account number
        String accNum = account.getAccountNumber();
        String uniqueSuffix = accNum.length() >= 7 ? accNum.substring(accNum.length() - 7) : accNum;
        String generatedIfsc = "ALIBN" + uniqueSuffix;
        if (!generatedIfsc.equals(account.getIfscCode())) {
            account.setIfscCode(generatedIfsc);
            changed = true;
        }
        if (changed) {
            accountRepository.save(account);
        }
        Map<String, Object> response = new HashMap<>();
        response.put("accountHolderName", customer.getName());
        response.put("accountNumber", account.getAccountNumber());
        response.put("ifscCode", account.getIfscCode());
        response.put("bankName", account.getBankName());
        response.put("branchName", account.getBranchName());
        response.put("accountType", account.getAccountType() != null ? account.getAccountType().name() : "SAVINGS");
        response.put("mmid", account.getMmid());
        return ResponseEntity.ok(response);
    }

    @PutMapping("/account/update-name")
    public ResponseEntity<?> updateAccountHolderName(Authentication auth, @RequestBody Map<String, String> body) {
        Customer customer = customerRepository.findByUserUsername(auth.getName()).orElseThrow();
        String newName = body.get("accountHolderName");
        if (newName == null || newName.trim().isEmpty()) {
            return ResponseEntity.badRequest().body(new ApiResponse("Name cannot be empty."));
        }
        customer.setName(newName.trim());
        customerRepository.save(customer);
        return ResponseEntity.ok(new ApiResponse("Account holder name updated successfully."));
    }

    // 2. UPI Integration
    @PostMapping("/upi/create")
    public ResponseEntity<?> createUpiId(Authentication auth, @RequestParam String upiPin) {
        Customer customer = customerRepository.findByUserUsername(auth.getName()).orElseThrow();
        Account account = accountRepository.findByCustomerUserUsername(auth.getName()).orElseThrow();
        if (upiProfileRepository.findByLinkedAccountId(account.getId()).isPresent()) {
            return ResponseEntity.badRequest().body(new ApiResponse("UPI ID already exists for this account"));
        }
        UpiProfile upiProfile = new UpiProfile();
        upiProfile.setUpiId(customer.getPhone() + "@alibank");
        upiProfile.setUpiPin(upiPin);
        upiProfile.setLinkedAccount(account);
        upiProfile.setQrCodeUrl("https://api.qrserver.com/v1/create-qr-code/?size=150x150&data=" + upiProfile.getUpiId());
        upiProfileRepository.save(upiProfile);
        return ResponseEntity.ok(new ApiResponse("UPI Profile created successfully: " + upiProfile.getUpiId()));
    }

    @GetMapping("/upi/profile")
    public ResponseEntity<?> getUpiProfile(Authentication auth) {
        Account account = accountRepository.findByCustomerUserUsername(auth.getName()).orElseThrow();
        UpiProfile upiProfile = upiProfileRepository.findByLinkedAccountId(account.getId()).orElse(null);
        if (upiProfile == null) return ResponseEntity.badRequest().body(new ApiResponse("UPI profile not found."));
        return ResponseEntity.ok(upiProfile);
    }

    // 3. Credit Card Module
    @PostMapping("/credit-card/apply")
    public ResponseEntity<?> applyCreditCard(Authentication auth, @RequestParam CardType cardType) {
        Customer customer = customerRepository.findByUserUsername(auth.getName()).orElseThrow();
        CreditCard card = new CreditCard();
        card.setCardNumber(UUID.randomUUID().toString().replace("-", "").substring(0, 16));
        card.setCardType(cardType);
        card.setCustomer(customer);
        BigDecimal limit = switch (cardType) {
            case SILVER -> new BigDecimal("50000");
            case GOLD -> new BigDecimal("100000");
            case PLATINUM -> new BigDecimal("500000");
            case SIGNATURE -> new BigDecimal("1000000");
        };
        card.setCreditLimit(limit);
        card.setAvailableCredit(limit);
        card.setRewardPoints(0);
        creditCardRepository.save(card);
        return ResponseEntity.ok(new ApiResponse("Credit Card applied successfully. Number: " + card.getCardNumber()));
    }

    @GetMapping("/credit-card/list")
    public ResponseEntity<?> listCreditCards(Authentication auth) {
        Customer customer = customerRepository.findByUserUsername(auth.getName()).orElseThrow();
        List<CreditCard> cards = creditCardRepository.findByCustomerId(customer.getId());
        return ResponseEntity.ok(cards);
    }

    @PostMapping("/credit-card/toggle-freeze")
    public ResponseEntity<?> toggleFreezeCard(Authentication auth, @RequestParam Long cardId) {
        CreditCard card = creditCardRepository.findById(cardId).orElseThrow();
        card.setFrozen(!card.isFrozen());
        creditCardRepository.save(card);
        return ResponseEntity.ok(new ApiResponse("Card freeze status updated."));
    }

    // 4. NFC Payment
    @PostMapping("/nfc/pay")
    public ResponseEntity<?> nfcPay(Authentication auth, @RequestParam String merchantToken, @RequestParam BigDecimal amount) {
        Customer customer = customerRepository.findByUserUsername(auth.getName()).orElseThrow();
        Account account = customer.getAccount();
        if (account.getBalance().compareTo(amount) < 0) {
            return ResponseEntity.badRequest().body(new ApiResponse("Insufficient funds for NFC Tap-to-Pay."));
        }
        account.setBalance(account.getBalance().subtract(amount));
        accountRepository.save(account);
        return ResponseEntity.ok(new ApiResponse("NFC Payment successful. Amount deducted: " + amount));
    }

    // 6. QR Code Payment
    @GetMapping("/qr/generate")
    public ResponseEntity<?> generateStaticQr(Authentication auth) {
        Customer customer = customerRepository.findByUserUsername(auth.getName()).orElseThrow();
        Account account = customer.getAccount();
        String qrData = "upi://pay?pa=" + customer.getPhone() + "@alibank&pn=" + customer.getName() + "&cu=INR";
        String qrUrl = "https://api.qrserver.com/v1/create-qr-code/?size=250x250&data=" + qrData;
        Map<String, String> map = new HashMap<>();
        map.put("qrCodeUrl", qrUrl);
        return ResponseEntity.ok(map);
    }
}
