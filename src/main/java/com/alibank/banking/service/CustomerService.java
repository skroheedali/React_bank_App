package com.alibank.banking.service;

import com.alibank.banking.dto.AccountResponse;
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
import com.alibank.banking.entity.Account;
import com.alibank.banking.entity.Beneficiary;
import com.alibank.banking.entity.BankTransaction;
import com.alibank.banking.entity.CardRequest;
import com.alibank.banking.entity.Customer;
import com.alibank.banking.entity.LoanApplication;
import com.alibank.banking.entity.User;
import com.alibank.banking.enums.AlertSeverity;
import com.alibank.banking.enums.AlertType;
import com.alibank.banking.enums.ApprovalStatus;
import com.alibank.banking.enums.TransactionStatus;
import com.alibank.banking.enums.TransactionType;
import com.alibank.banking.exception.BadRequestException;
import com.alibank.banking.exception.InsufficientBalanceException;
import com.alibank.banking.exception.ResourceNotFoundException;
import com.alibank.banking.repository.AccountRepository;
import com.alibank.banking.repository.BeneficiaryRepository;
import com.alibank.banking.repository.BankTransactionRepository;
import com.alibank.banking.repository.CardRequestRepository;
import com.alibank.banking.repository.CustomerRepository;
import com.alibank.banking.repository.LoanApplicationRepository;
import com.alibank.banking.repository.UserRepository;
import com.alibank.banking.service.internal.InternalAuditService;
import com.alibank.banking.service.internal.ManagerAlertService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Locale;

@Service
public class CustomerService {

    private final AccountRepository accountRepository;
    private final CustomerRepository customerRepository;
    private final UserRepository userRepository;
    private final BeneficiaryRepository beneficiaryRepository;
    private final BankTransactionRepository transactionRepository;
    private final LoanApplicationRepository loanApplicationRepository;
    private final CardRequestRepository cardRequestRepository;
    private final PasswordEncoder passwordEncoder;
    private final ManagerAlertService managerAlertService;
    private final InternalAuditService internalAuditService;
    private final DateTimeFormatter dateTimeFormatter;

    public CustomerService(AccountRepository accountRepository,
                           CustomerRepository customerRepository,
                           UserRepository userRepository,
                           BeneficiaryRepository beneficiaryRepository,
                           BankTransactionRepository transactionRepository,
                           LoanApplicationRepository loanApplicationRepository,
                           CardRequestRepository cardRequestRepository,
                           PasswordEncoder passwordEncoder,
                           ManagerAlertService managerAlertService,
                           InternalAuditService internalAuditService,
                           @Value("${app.date.format:dd-MM-yyyy HH:mm:ss}") String dateFormat) {
        this.accountRepository = accountRepository;
        this.customerRepository = customerRepository;
        this.userRepository = userRepository;
        this.beneficiaryRepository = beneficiaryRepository;
        this.transactionRepository = transactionRepository;
        this.loanApplicationRepository = loanApplicationRepository;
        this.cardRequestRepository = cardRequestRepository;
        this.passwordEncoder = passwordEncoder;
        this.managerAlertService = managerAlertService;
        this.internalAuditService = internalAuditService;
        this.dateTimeFormatter = DateTimeFormatter.ofPattern(dateFormat);
    }

    public AccountResponse getAccount(String username) {
        Account account = accountRepository.findByCustomerUserUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found for user"));

        AccountResponse response = new AccountResponse();
        response.setAccountNumber(account.getAccountNumber());
        response.setBalance(account.getBalance());
        response.setCustomerName(account.getCustomer().getName());
        response.setAccountType(account.getAccountType().name());
        return response;
    }

    public List<TransactionResponse> getTransactions(String username, String fromDate, String toDate, String type, String status) {
        Account account = accountRepository.findByCustomerUserUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found for user"));

        List<BankTransaction> transactions = transactionRepository.findByAccountIdOrderByDateDesc(account.getId());
        LocalDate from = parseDate(fromDate);
        LocalDate to = parseDate(toDate);
        String normalizedType = normalize(type);
        String normalizedStatus = normalize(status);

        return transactions.stream()
                .filter(txn -> isWithinDateRange(txn, from, to))
                .filter(txn -> normalizedType == null || txn.getTransactionType().name().equals(normalizedType))
                .filter(txn -> normalizedStatus == null || txn.getStatus().name().equals(normalizedStatus))
                .map(this::mapTransaction)
                .toList();
    }

    public String exportTransactionsCsv(String username, String fromDate, String toDate, String type, String status) {
        List<TransactionResponse> transactions = getTransactions(username, fromDate, toDate, type, status);
        StringBuilder csv = new StringBuilder();
        csv.append("ID,Type,Status,Amount,Date,AccountNumber,ReferenceAccountNumber\n");
        for (TransactionResponse txn : transactions) {
            csv.append(txn.getId()).append(',')
                    .append(txn.getTransactionType()).append(',')
                    .append(txn.getStatus()).append(',')
                    .append(txn.getAmount()).append(',')
                    .append('"').append(txn.getDate()).append('"').append(',')
                    .append(txn.getAccountNumber()).append(',')
                    .append(txn.getReferenceAccountNumber() == null ? "" : txn.getReferenceAccountNumber())
                    .append('\n');
        }
        return csv.toString();
    }

    public List<BeneficiaryResponse> getBeneficiaries(String username) {
        return beneficiaryRepository.findByCustomerUserUsernameOrderByIdDesc(username)
                .stream()
                .map(this::mapBeneficiary)
                .toList();
    }

    @Transactional
    public BeneficiaryResponse addBeneficiary(String username, BeneficiaryRequest request) {
        Account ownerAccount = accountRepository.findByCustomerUserUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found for user"));

        if (ownerAccount.getAccountNumber().equals(request.getAccountNumber())) {
            throw new BadRequestException("Cannot add your own account as beneficiary");
        }

        accountRepository.findByAccountNumber(request.getAccountNumber())
                .orElseThrow(() -> new ResourceNotFoundException("Beneficiary account does not exist"));

        if (beneficiaryRepository.existsByCustomerUserUsernameAndAccountNumber(username, request.getAccountNumber())) {
            throw new BadRequestException("Beneficiary already added");
        }

        Customer customer = ownerAccount.getCustomer();
        Beneficiary beneficiary = new Beneficiary();
        beneficiary.setNickname(request.getNickname().trim());
        beneficiary.setAccountNumber(request.getAccountNumber().trim());
        beneficiary.setCustomer(customer);
        beneficiaryRepository.save(beneficiary);
        return mapBeneficiary(beneficiary);
    }

    public ProfileResponse getProfile(String username) {
        Customer customer = customerRepository.findByUserUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found"));

        ProfileResponse response = new ProfileResponse();
        response.setName(customer.getName());
        response.setEmail(customer.getEmail());
        response.setPhone(customer.getPhone());
        response.setUsername(customer.getUser().getUsername());
        response.setNotificationsEnabled(customer.getUser().isNotificationsEnabled());
        return response;
    }

    @Transactional
    public ProfileResponse updateProfile(String username, UpdateProfileRequest request) {
        Customer customer = customerRepository.findByUserUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found"));

        if (!customer.getEmail().equalsIgnoreCase(request.getEmail()) && customerRepository.existsByEmail(request.getEmail())) {
            throw new BadRequestException("Email already exists");
        }

        customer.setName(request.getName().trim());
        customer.setEmail(request.getEmail().trim());
        customer.setPhone(request.getPhone().trim());
        customerRepository.save(customer);
        return getProfile(username);
    }

    @Transactional
    public void changePassword(String username, ChangePasswordRequest request) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        if (!passwordEncoder.matches(request.getCurrentPassword(), user.getPassword())) {
            throw new BadRequestException("Current password is incorrect");
        }

        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);
    }

    @Transactional
    public ProfileResponse updateSettings(String username, UpdateSettingsRequest request) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        user.setMpin(request.getMpin());
        user.setNotificationsEnabled(request.getNotificationsEnabled() == null || request.getNotificationsEnabled());
        userRepository.save(user);
        return getProfile(username);
    }

    public CardResponse getCard(String username) {
        Account account = accountRepository.findByCustomerUserUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found for user"));
        User user = account.getCustomer().getUser();

        String accountNumber = account.getAccountNumber();
        String last4 = accountNumber.length() >= 4 ? accountNumber.substring(accountNumber.length() - 4) : accountNumber;
        CardResponse response = new CardResponse();
        response.setCardType("VISA DEBIT");
        response.setCardNumberMasked("**** **** **** " + last4);
        response.setExpiry("12/29");
        response.setHolderName(account.getCustomer().getName());
        response.setStatus(user.isCardBlocked() ? "BLOCKED" : "ACTIVE");
        return response;
    }

    @Transactional
    public CardResponse toggleCardBlock(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        user.setCardBlocked(!user.isCardBlocked());
        userRepository.save(user);
        return getCard(username);
    }

    public LoanResponse getLoan(String username) {
        Customer customer = customerRepository.findByUserUsername(username)
            .orElseThrow(() -> new ResourceNotFoundException("Customer not found"));

        LoanApplication latest = loanApplicationRepository.findAll().stream()
            .filter(loan -> loan.getCustomer().getId().equals(customer.getId()))
            .max((a, b) -> Long.compare(a.getId(), b.getId()))
            .orElse(null);

        LoanResponse response = new LoanResponse();
        if (latest == null) {
            response.setLoanType("N/A");
            response.setStatus("NO_ACTIVE_LOAN");
            response.setOutstandingAmount(BigDecimal.ZERO);
            response.setEmiAmount(BigDecimal.ZERO);
            response.setNextDueDate("-");
            return response;
        }

        response.setLoanType(latest.getLoanType());
        response.setStatus(latest.getStatus().name());
        response.setOutstandingAmount(latest.getAmount());
        response.setEmiAmount((latest.getStatus() == ApprovalStatus.APPROVED || latest.getStatus() == ApprovalStatus.ACTIVE)
            ? latest.getAmount().multiply(new BigDecimal("0.05")).setScale(2, RoundingMode.HALF_UP)
            : BigDecimal.ZERO);
        response.setNextDueDate((latest.getStatus() == ApprovalStatus.APPROVED || latest.getStatus() == ApprovalStatus.ACTIVE)
            ? LocalDate.now().plus(1, ChronoUnit.MONTHS).toString()
            : "-");
        return response;
    }

    @Transactional
    public LoanResponse applyLoan(String username, LoanApplyRequest request) {
        Customer customer = customerRepository.findByUserUsername(username)
            .orElseThrow(() -> new ResourceNotFoundException("Customer not found"));

        LoanApplication loanApplication = new LoanApplication();
        loanApplication.setCustomer(customer);
        loanApplication.setLoanType(request.getLoanType().trim().toUpperCase(Locale.ROOT));
        loanApplication.setAmount(request.getAmount());
        loanApplication.setDurationMonths(request.getLoanDurationMonths());
        loanApplication.setRequestedCustomerId(request.getCustomerId());
        loanApplication.setIncome(request.getIncome());
        loanApplication.setPurpose(request.getPurpose());
        loanApplication.setStatus(ApprovalStatus.PENDING);
        loanApplicationRepository.save(loanApplication);

        if (request.getAmount().compareTo(new BigDecimal("5000000")) > 0) {
            managerAlertService.raise(
                    AlertType.FRAUD_DETECTED,
                    AlertSeverity.HIGH,
                    "High-value loan application",
                    "Loan amount exceeds review limit for customer " + customer.getId() + ": " + request.getAmount(),
                    customer.getId(),
                    null,
                    null
            );
        }
        return getLoan(username);
    }

    public List<LoanHistoryResponse> getLoanHistory(String username) {
        Customer customer = customerRepository.findByUserUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found"));

        return loanApplicationRepository.findByCustomerIdOrderByIdDesc(customer.getId())
                .stream()
                .map(this::mapLoanHistory)
                .toList();
    }

        @Transactional
        public void requestCard(String username, String cardType) {
        Customer customer = customerRepository.findByUserUsername(username)
            .orElseThrow(() -> new ResourceNotFoundException("Customer not found"));
        CardRequest cardRequest = new CardRequest();
        cardRequest.setCustomer(customer);
        cardRequest.setCardType(cardType == null || cardType.isBlank() ? "CREDIT" : cardType.toUpperCase(Locale.ROOT));
        cardRequest.setStatus(ApprovalStatus.PENDING);
        cardRequestRepository.save(cardRequest);
        }

    @Transactional
    public void transfer(String username, TransferRequest request, HttpServletRequest httpServletRequest) {
        Account sender = accountRepository.findByCustomerUserUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("Sender account not found"));

        String clientIp = resolveClientIp(httpServletRequest);

        if (sender.getCustomer().isFrozen()) {
            throw new BadRequestException("Your account is frozen. Contact bank support");
        }

        if (sender.getCustomer().isBlocked() || !sender.getCustomer().isActive()) {
            throw new BadRequestException("Your account is blocked/deactivated. Contact bank support");
        }

        if (sender.getAccountNumber().equals(request.getToAccountNumber())) {
            throw new BadRequestException("Cannot transfer to same account");
        }

        String senderAccountNumber = sender.getAccountNumber();
        String receiverAccountNumber = request.getToAccountNumber();

        Account firstLock;
        Account secondLock;
        if (senderAccountNumber.compareTo(receiverAccountNumber) < 0) {
            firstLock = accountRepository.findByAccountNumberForUpdate(senderAccountNumber)
                    .orElseThrow(() -> new ResourceNotFoundException("Sender account not found"));
            secondLock = accountRepository.findByAccountNumberForUpdate(receiverAccountNumber)
                    .orElseThrow(() -> new ResourceNotFoundException("Receiver account not found"));
        } else {
            firstLock = accountRepository.findByAccountNumberForUpdate(receiverAccountNumber)
                    .orElseThrow(() -> new ResourceNotFoundException("Receiver account not found"));
            secondLock = accountRepository.findByAccountNumberForUpdate(senderAccountNumber)
                    .orElseThrow(() -> new ResourceNotFoundException("Sender account not found"));
        }

        Account lockedSender = firstLock.getAccountNumber().equals(senderAccountNumber) ? firstLock : secondLock;
        Account lockedReceiver = firstLock.getAccountNumber().equals(receiverAccountNumber) ? firstLock : secondLock;

        if (lockedReceiver.getCustomer().isFrozen()) {
            throw new BadRequestException("Receiver account is frozen");
        }

        if (!lockedSender.isActive()) {
            throw new BadRequestException("Your bank account is deactivated");
        }

        if (!lockedReceiver.isActive()) {
            throw new BadRequestException("Receiver bank account is deactivated");
        }

        BigDecimal amount = request.getAmount();

        if (lockedSender.getTransactionLimit() != null && amount.compareTo(lockedSender.getTransactionLimit()) > 0) {
            recordFailedTransfer(lockedSender, amount, lockedReceiver.getAccountNumber(), clientIp,
                    "Transfer exceeds account transaction limit " + lockedSender.getTransactionLimit());
            throw new BadRequestException("Transfer exceeds your account transaction limit");
        }

        if (lockedSender.getBalance().compareTo(amount) < 0) {
            recordFailedTransfer(lockedSender, amount, lockedReceiver.getAccountNumber(), clientIp,
                    "Insufficient balance. available=" + lockedSender.getBalance());
            throw new InsufficientBalanceException("Insufficient balance for transfer");
        }

        lockedSender.setBalance(lockedSender.getBalance().subtract(amount));
        lockedReceiver.setBalance(lockedReceiver.getBalance().add(amount));

        accountRepository.save(lockedSender);
        accountRepository.save(lockedReceiver);

        createTransaction(lockedSender, TransactionType.DEBIT, amount, lockedReceiver.getAccountNumber(), TransactionStatus.SUCCESS, null, clientIp);
        createTransaction(lockedReceiver, TransactionType.CREDIT, amount, lockedSender.getAccountNumber(), TransactionStatus.SUCCESS, null, clientIp);
        evaluateSuspiciousPatterns(lockedSender, amount, clientIp);
    }

    private void createTransaction(Account account,
                                   TransactionType type,
                                   BigDecimal amount,
                                   String referenceAccount,
                                   TransactionStatus status,
                                   String failureReason,
                                   String clientIp) {
        BankTransaction transaction = new BankTransaction();
        transaction.setAccount(account);
        transaction.setTransactionType(type);
        transaction.setStatus(status);
        transaction.setAmount(amount);
        transaction.setReferenceAccountNumber(referenceAccount);
        transaction.setDate(LocalDateTime.now());
        transaction.setFailureReason(failureReason);
        transaction.setClientIp(clientIp);
        transactionRepository.save(transaction);
    }

    private void recordFailedTransfer(Account account,
                                      BigDecimal attemptedAmount,
                                      String toAccount,
                                      String clientIp,
                                      String reason) {
        createTransaction(account, TransactionType.DEBIT, attemptedAmount, toAccount, TransactionStatus.FAILED, reason, clientIp);
        internalAuditService.log(
                account.getCustomer().getUser().getUsername(),
                "TRANSFER_FAILED",
                "ACCOUNT",
                account.getAccountNumber(),
                "customerId=" + account.getCustomer().getId() + ", attemptedAmount=" + attemptedAmount +
                        ", availableBalance=" + account.getBalance() + ", ip=" + clientIp + ", reason=" + reason
        );
        managerAlertService.raise(
                AlertType.FAILED_HIGH_VALUE_TRANSACTION,
                attemptedAmount.compareTo(new BigDecimal("10000")) > 0 ? AlertSeverity.CRITICAL : AlertSeverity.HIGH,
                "Failed transfer attempt",
                "Customer " + account.getCustomer().getId() + " failed transfer of " + attemptedAmount +
                        " from account " + account.getAccountNumber() + " (available " + account.getBalance() + ")",
                account.getCustomer().getId(),
                account.getAccountNumber(),
                null
        );
    }

    private void evaluateSuspiciousPatterns(Account sender, BigDecimal amount, String clientIp) {
        LocalDateTime tenMinutesAgo = LocalDateTime.now().minusMinutes(10);
        long recentCount = transactionRepository.countByAccountIdAndDateAfter(sender.getId(), tenMinutesAgo);

        if (recentCount >= 6) {
            managerAlertService.raise(
                    AlertType.FRAUD_DETECTED,
                    AlertSeverity.HIGH,
                    "High transaction frequency",
                    "Account " + sender.getAccountNumber() + " made " + recentCount + " transactions in 10 minutes",
                    sender.getCustomer().getId(),
                    sender.getAccountNumber(),
                    null
            );
        }

        if (amount.compareTo(new BigDecimal("200000")) >= 0) {
            managerAlertService.raise(
                    AlertType.LARGE_WITHDRAWAL,
                    AlertSeverity.CRITICAL,
                    "Very high transfer amount",
                    "Account " + sender.getAccountNumber() + " initiated high-value transfer: " + amount + " from IP " + clientIp,
                    sender.getCustomer().getId(),
                    sender.getAccountNumber(),
                    null
            );
        }
    }

    private String resolveClientIp(HttpServletRequest request) {
        if (request == null) {
            return "unknown";
        }
        String forwarded = request.getHeader("X-Forwarded-For");
        if (forwarded != null && !forwarded.isBlank()) {
            return forwarded.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }

    private TransactionResponse mapTransaction(BankTransaction transaction) {
        TransactionResponse response = new TransactionResponse();
        response.setId(transaction.getId());
        response.setTransactionType(transaction.getTransactionType().name());
        response.setAmount(transaction.getAmount());
        response.setDate(transaction.getDate().format(dateTimeFormatter));
        response.setStatus(transaction.getStatus() == null ? "SUCCESS" : transaction.getStatus().name());
        response.setAccountNumber(transaction.getAccount().getAccountNumber());
        response.setReferenceAccountNumber(transaction.getReferenceAccountNumber());
        return response;
    }

    private BeneficiaryResponse mapBeneficiary(Beneficiary beneficiary) {
        BeneficiaryResponse response = new BeneficiaryResponse();
        response.setId(beneficiary.getId());
        response.setNickname(beneficiary.getNickname());
        response.setAccountNumber(beneficiary.getAccountNumber());
        return response;
    }

    private LocalDate parseDate(String dateText) {
        if (dateText == null || dateText.isBlank()) {
            return null;
        }
        try {
            return LocalDate.parse(dateText);
        } catch (DateTimeParseException ex) {
            throw new BadRequestException("Invalid date format. Use yyyy-MM-dd");
        }
    }

    private boolean isWithinDateRange(BankTransaction txn, LocalDate from, LocalDate to) {
        LocalDate txnDate = txn.getDate().toLocalDate();
        if (from != null && txnDate.isBefore(from)) {
            return false;
        }
        if (to != null && txnDate.isAfter(to)) {
            return false;
        }
        return true;
    }

    private String normalize(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim().toUpperCase(Locale.ROOT);
    }

    private LoanHistoryResponse mapLoanHistory(LoanApplication loanApplication) {
        LoanHistoryResponse response = new LoanHistoryResponse();
        response.setLoanId("LN" + loanApplication.getId());
        response.setCustomerId(loanApplication.getRequestedCustomerId() == null
                ? "CUST" + loanApplication.getCustomer().getId()
                : loanApplication.getRequestedCustomerId());
        response.setLoanType(loanApplication.getLoanType());
        response.setAmount(loanApplication.getAmount());
        response.setDurationMonths(loanApplication.getDurationMonths());
        response.setStatus(loanApplication.getStatus().name());
        response.setDecisionNote(loanApplication.getDecisionNote());
        return response;
    }
}
