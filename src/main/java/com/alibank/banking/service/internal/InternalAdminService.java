package com.alibank.banking.service.internal;

import com.alibank.banking.dto.internal.AdminCustomerRequest;
import com.alibank.banking.dto.internal.AdminStaffRequest;
import com.alibank.banking.dto.internal.MonthlyTransactionPoint;
import com.alibank.banking.dto.internal.OverviewResponse;
import com.alibank.banking.entity.Account;
import com.alibank.banking.entity.AdminUser;
import com.alibank.banking.entity.BankTransaction;
import com.alibank.banking.entity.CardRequest;
import com.alibank.banking.entity.Customer;
import com.alibank.banking.entity.LoanApplication;
import com.alibank.banking.entity.ManagerAlert;
import com.alibank.banking.entity.RoleEntity;
import com.alibank.banking.entity.SystemSetting;
import com.alibank.banking.entity.User;
import com.alibank.banking.enums.AccountType;
import com.alibank.banking.enums.AdminRoleName;
import com.alibank.banking.enums.AlertSeverity;
import com.alibank.banking.enums.AlertType;
import com.alibank.banking.enums.ApprovalStatus;
import com.alibank.banking.enums.KycStatus;
import com.alibank.banking.enums.Role;
import com.alibank.banking.enums.TransactionStatus;
import com.alibank.banking.enums.TransactionType;
import com.alibank.banking.exception.BadRequestException;
import com.alibank.banking.exception.ResourceNotFoundException;
import com.alibank.banking.repository.AccountRepository;
import com.alibank.banking.repository.AdminUserRepository;
import com.alibank.banking.repository.BankTransactionRepository;
import com.alibank.banking.repository.CardRequestRepository;
import com.alibank.banking.repository.CustomerRepository;
import com.alibank.banking.repository.LoanApplicationRepository;
import com.alibank.banking.repository.RoleEntityRepository;
import com.alibank.banking.repository.SystemSettingRepository;
import com.alibank.banking.repository.UserRepository;
import com.alibank.banking.service.AccountNumberGenerator;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Service
public class InternalAdminService {

    private final CustomerRepository customerRepository;
    private final AccountRepository accountRepository;
    private final BankTransactionRepository bankTransactionRepository;
    private final LoanApplicationRepository loanApplicationRepository;
    private final CardRequestRepository cardRequestRepository;
    private final UserRepository userRepository;
    private final RoleEntityRepository roleEntityRepository;
    private final AdminUserRepository adminUserRepository;
    private final SystemSettingRepository systemSettingRepository;
    private final AccountNumberGenerator accountNumberGenerator;
    private final PasswordEncoder passwordEncoder;
    private final InternalAuditService auditService;
    private final ManagerAlertService managerAlertService;

    public InternalAdminService(CustomerRepository customerRepository,
                                AccountRepository accountRepository,
                                BankTransactionRepository bankTransactionRepository,
                                LoanApplicationRepository loanApplicationRepository,
                                CardRequestRepository cardRequestRepository,
                                UserRepository userRepository,
                                RoleEntityRepository roleEntityRepository,
                                AdminUserRepository adminUserRepository,
                                SystemSettingRepository systemSettingRepository,
                                AccountNumberGenerator accountNumberGenerator,
                                PasswordEncoder passwordEncoder,
                                InternalAuditService auditService,
                                ManagerAlertService managerAlertService) {
        this.customerRepository = customerRepository;
        this.accountRepository = accountRepository;
        this.bankTransactionRepository = bankTransactionRepository;
        this.loanApplicationRepository = loanApplicationRepository;
        this.cardRequestRepository = cardRequestRepository;
        this.userRepository = userRepository;
        this.roleEntityRepository = roleEntityRepository;
        this.adminUserRepository = adminUserRepository;
        this.systemSettingRepository = systemSettingRepository;
        this.accountNumberGenerator = accountNumberGenerator;
        this.passwordEncoder = passwordEncoder;
        this.auditService = auditService;
        this.managerAlertService = managerAlertService;
    }

    public OverviewResponse getOverview() {
        OverviewResponse response = new OverviewResponse();
        response.setTotalCustomers(customerRepository.count());
        response.setTotalBankBalance(accountRepository.sumAllBalances());

        LocalDateTime dayStart = LocalDate.now().atStartOfDay();
        response.setDailyTransactions(bankTransactionRepository.countByDateBetween(dayStart, LocalDateTime.now()));
        long approvedLoans = loanApplicationRepository.findByStatusOrderByIdDesc(ApprovalStatus.APPROVED).size();
        long activeLoans = loanApplicationRepository.findByStatusOrderByIdDesc(ApprovalStatus.ACTIVE).size();
        response.setActiveLoans(approvedLoans + activeLoans);
        response.setFraudAlerts(managerAlertService.unresolvedCount());
        response.setDailyRevenue(calculateDailyRevenue(dayStart));

        List<MonthlyTransactionPoint> points = new ArrayList<>();
        for (int i = 5; i >= 0; i--) {
            YearMonth ym = YearMonth.now().minusMonths(i);
            LocalDateTime from = ym.atDay(1).atStartOfDay();
            LocalDateTime to = ym.atEndOfMonth().atTime(23, 59, 59);
            points.add(new MonthlyTransactionPoint(ym.getMonth().name().substring(0, 3), bankTransactionRepository.countByDateBetween(from, to)));
        }
        response.setMonthlyTransactions(points);
        return response;
    }

    @Transactional
    public Map<String, Object> createCustomer(AdminCustomerRequest request, String actor) {
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new BadRequestException("Username already exists");
        }
        if (customerRepository.existsByEmail(request.getEmail())) {
            throw new BadRequestException("Email already exists");
        }

        User user = new User();
        user.setUsername(request.getUsername());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole(Role.CUSTOMER);
        user = userRepository.save(user);

        Customer customer = new Customer();
        customer.setName(request.getName());
        customer.setEmail(request.getEmail());
        customer.setPhone(request.getPhone());
        customer.setAddress(request.getAddress());
        customer.setKycStatus(KycStatus.PENDING);
        customer.setActive(true);
        customer.setUser(user);
        customer = customerRepository.save(customer);

        Account account = new Account();
        account.setCustomer(customer);
        account.setAccountNumber(accountNumberGenerator.generate());
        account.setBalance(request.getInitialDeposit());
        account.setAccountType(AccountType.valueOf(request.getAccountType().trim().toUpperCase(Locale.ROOT)));
        account.setActive(true);
        accountRepository.save(account);

        auditService.log(actor, "CREATE_CUSTOMER", "CUSTOMER", String.valueOf(customer.getId()), "Created customer account");
        return customerMap(customer);
    }

    public List<Map<String, Object>> listCustomers(String q) {
        List<Customer> customers;
        if (q == null || q.isBlank()) {
            customers = customerRepository.findAll();
        } else {
            customers = customerRepository.findByNameContainingIgnoreCaseOrEmailContainingIgnoreCaseOrPhoneContainingIgnoreCase(q, q, q);
        }
        return customers.stream().map(this::customerMap).toList();
    }

    @Transactional
    public Map<String, Object> updateCustomer(Long id, Map<String, String> payload, String actor) {
        Customer customer = customerRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Customer not found"));
        if (payload.containsKey("name")) customer.setName(payload.get("name"));
        if (payload.containsKey("email")) customer.setEmail(payload.get("email"));
        if (payload.containsKey("phone")) customer.setPhone(payload.get("phone"));
        if (payload.containsKey("address")) customer.setAddress(payload.get("address"));
        if (payload.containsKey("kycStatus")) customer.setKycStatus(KycStatus.valueOf(payload.get("kycStatus").toUpperCase(Locale.ROOT)));
        if (payload.containsKey("blocked")) customer.setBlocked(Boolean.parseBoolean(payload.get("blocked")));
        if (payload.containsKey("active")) customer.setActive(Boolean.parseBoolean(payload.get("active")));
        customerRepository.save(customer);
        auditService.log(actor, "UPDATE_CUSTOMER", "CUSTOMER", String.valueOf(id), "Updated customer profile");
        return customerMap(customer);
    }

    @Transactional
    public void freezeCustomer(Long id, boolean freeze, String actor) {
        Customer customer = customerRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Customer not found"));
        customer.setFrozen(freeze);
        customerRepository.save(customer);
        auditService.log(actor, freeze ? "FREEZE_ACCOUNT" : "UNFREEZE_ACCOUNT", "CUSTOMER", String.valueOf(id), "freeze=" + freeze);
    }

    @Transactional
    public Map<String, Object> blockCustomer(Long id, boolean blocked, String actor) {
        Customer customer = customerRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Customer not found"));
        customer.setBlocked(blocked);
        customerRepository.save(customer);
        auditService.log(actor, blocked ? "BLOCK_CUSTOMER" : "UNBLOCK_CUSTOMER", "CUSTOMER", String.valueOf(id), "blocked=" + blocked);
        return customerMap(customer);
    }

    @Transactional
    public Map<String, Object> deactivateCustomer(Long id, boolean active, String actor) {
        Customer customer = customerRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Customer not found"));
        customer.setActive(active);
        customerRepository.save(customer);
        if (!active) {
            accountRepository.findByCustomerIdOrderByIdDesc(id).forEach(account -> {
                account.setActive(false);
                accountRepository.save(account);
            });
        }
        auditService.log(actor, active ? "ACTIVATE_CUSTOMER" : "DEACTIVATE_CUSTOMER", "CUSTOMER", String.valueOf(id), "active=" + active);
        return customerMap(customer);
    }

    @Transactional
    public Map<String, String> resetCustomerCredentials(Long id, String actor) {
        Customer customer = customerRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Customer not found"));
        String tempPassword = "AliBank@" + (1000 + (int) (Math.random() * 9000));
        customer.getUser().setPassword(passwordEncoder.encode(tempPassword));
        userRepository.save(customer.getUser());
        auditService.log(actor, "RESET_CUSTOMER_CREDENTIAL", "CUSTOMER", String.valueOf(id), "Credentials reset by manager");
        return Map.of("message", "Temporary password generated", "temporaryPassword", tempPassword);
    }

    public Map<String, Object> customerProfile(Long id) {
        Customer customer = customerRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Customer not found"));
        List<Map<String, Object>> accounts = accountRepository.findByCustomerIdOrderByIdDesc(id).stream().map(this::accountMap).toList();
        List<Map<String, Object>> history = bankTransactionRepository.findByAccountCustomerIdOrderByDateDesc(id).stream().limit(100).map(this::transactionMap).toList();

        Map<String, Object> profile = customerMap(customer);
        profile.put("accounts", accounts);
        profile.put("transactions", history);
        return profile;
    }

    @Transactional
    public void deleteCustomer(Long id, String actor) {
        Customer customer = customerRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Customer not found"));
        accountRepository.findByCustomerIdOrderByIdDesc(id).forEach(accountRepository::delete);
        customerRepository.delete(customer);
        userRepository.delete(customer.getUser());
        auditService.log(actor, "DELETE_CUSTOMER", "CUSTOMER", String.valueOf(id), "Customer deleted");
    }

    @Transactional
    public Map<String, Object> closeCustomer(Long id, String actor) {
        Customer customer = customerRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Customer not found"));
        customer.setActive(false);
        customer.setBlocked(true);
        customer.setFrozen(true);
        customerRepository.save(customer);
        accountRepository.findByCustomerIdOrderByIdDesc(id).forEach(account -> {
            account.setActive(false);
            accountRepository.save(account);
        });
        auditService.log(actor, "CLOSE_CUSTOMER", "CUSTOMER", String.valueOf(id), "Customer account closed");
        return customerMap(customer);
    }

    @Transactional
    public Map<String, Object> createAccount(Long customerId, String accountType, BigDecimal initialDeposit, String actor) {
        Customer customer = customerRepository.findById(customerId).orElseThrow(() -> new ResourceNotFoundException("Customer not found"));
        Account account = new Account();
        account.setCustomer(customer);
        account.setAccountNumber(accountNumberGenerator.generate());
        account.setBalance(initialDeposit == null ? BigDecimal.ZERO : initialDeposit);
        account.setAccountType(AccountType.valueOf(accountType.toUpperCase(Locale.ROOT)));
        account.setActive(true);
        accountRepository.save(account);

        auditService.log(actor, "CREATE_ACCOUNT", "ACCOUNT", String.valueOf(account.getId()), "type=" + account.getAccountType().name());
        return accountMap(account);
    }

    public List<Map<String, Object>> listAccounts(Long customerId) {
        List<Account> accounts = customerId == null
                ? accountRepository.findAll()
                : accountRepository.findByCustomerIdOrderByIdDesc(customerId);
        return accounts.stream().sorted(Comparator.comparing(Account::getId).reversed()).map(this::accountMap).toList();
    }

    @Transactional
    public Map<String, Object> updateAccount(Long id, Map<String, String> payload, String actor) {
        Account account = accountRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Account not found"));
        if (payload.containsKey("accountType")) {
            account.setAccountType(AccountType.valueOf(payload.get("accountType").toUpperCase(Locale.ROOT)));
        }
        if (payload.containsKey("transactionLimit")) {
            account.setTransactionLimit(new BigDecimal(payload.get("transactionLimit")));
        }
        if (payload.containsKey("active")) {
            account.setActive(Boolean.parseBoolean(payload.get("active")));
        }
        accountRepository.save(account);
        auditService.log(actor, "UPDATE_ACCOUNT", "ACCOUNT", String.valueOf(id), payload.toString());
        return accountMap(account);
    }

    public List<Map<String, Object>> listTransactions(String fromDate,
                                                      String toDate,
                                                      String status,
                                                      Long customerId,
                                                      BigDecimal minAmount,
                                                      BigDecimal maxAmount) {
        TransactionStatus parsedStatus = (status == null || status.isBlank()) ? null : TransactionStatus.valueOf(status.toUpperCase(Locale.ROOT));
        LocalDateTime from = (fromDate == null || fromDate.isBlank()) ? null : LocalDate.parse(fromDate).atStartOfDay();
        LocalDateTime to = (toDate == null || toDate.isBlank()) ? null : LocalDate.parse(toDate).atTime(23, 59, 59);

        return bankTransactionRepository.searchAdvanced(parsedStatus, from, to, customerId, minAmount, maxAmount)
                .stream()
                .map(this::transactionMap)
                .toList();
    }

    @Transactional
    public void markSuspicious(Long id, boolean suspicious, String actor) {
        BankTransaction txn = bankTransactionRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Transaction not found"));
        txn.setSuspicious(suspicious);
        bankTransactionRepository.save(txn);
        auditService.log(actor, "MARK_SUSPICIOUS", "TRANSACTION", String.valueOf(id), "suspicious=" + suspicious);
        if (suspicious) {
            managerAlertService.raise(
                    AlertType.FRAUD_DETECTED,
                    AlertSeverity.HIGH,
                    "Transaction flagged as suspicious",
                    "Transaction " + txn.getId() + " was flagged by manager",
                    txn.getAccount().getCustomer().getId(),
                    txn.getAccount().getAccountNumber(),
                    txn.getId()
            );
        }
    }

    @Transactional
    public Map<String, Object> blockTransaction(Long id, String actor) {
        BankTransaction txn = bankTransactionRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Transaction not found"));
        txn.setStatus(TransactionStatus.REJECTED);
        txn.setSuspicious(true);
        txn.setFailureReason("Blocked by manager");
        bankTransactionRepository.save(txn);
        auditService.log(actor, "BLOCK_TRANSACTION", "TRANSACTION", String.valueOf(id), "Blocked by manager");
        managerAlertService.raise(
                AlertType.FRAUD_DETECTED,
                AlertSeverity.HIGH,
                "Transaction blocked",
                "Manager blocked transaction " + txn.getId(),
                txn.getAccount().getCustomer().getId(),
                txn.getAccount().getAccountNumber(),
                txn.getId()
        );
        return transactionMap(txn);
    }

    @Transactional
    public Map<String, Object> reverseTransaction(Long id, String actor) {
        BankTransaction txn = bankTransactionRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Transaction not found"));
        if (txn.isReversed()) {
            throw new BadRequestException("Transaction already reversed");
        }

        if (txn.getTransactionType() != TransactionType.DEBIT || txn.getReferenceAccountNumber() == null || txn.getReferenceAccountNumber().isBlank()) {
            if (txn.getStatus() != TransactionStatus.FAILED && txn.getStatus() != TransactionStatus.REJECTED) {
                throw new BadRequestException("Only debit transfer or failed/rejected transactions can be reversed");
            }
            txn.setReversed(true);
            txn.setStatus(TransactionStatus.REVERSED);
            bankTransactionRepository.save(txn);
            auditService.log(actor, "REVERSE_TRANSACTION", "TRANSACTION", String.valueOf(id), "Failed transaction reversed");
            return transactionMap(txn);
        }

        Account sender = accountRepository.findByAccountNumberForUpdate(txn.getAccount().getAccountNumber())
                .orElseThrow(() -> new ResourceNotFoundException("Sender account not found"));
        Account receiver = accountRepository.findByAccountNumberForUpdate(txn.getReferenceAccountNumber())
                .orElseThrow(() -> new ResourceNotFoundException("Receiver account not found"));

        if (receiver.getBalance().compareTo(txn.getAmount()) < 0) {
            throw new BadRequestException("Cannot reverse. Receiver has insufficient balance");
        }

        receiver.setBalance(receiver.getBalance().subtract(txn.getAmount()));
        sender.setBalance(sender.getBalance().add(txn.getAmount()));
        accountRepository.save(receiver);
        accountRepository.save(sender);

        txn.setReversed(true);
        txn.setStatus(TransactionStatus.REVERSED);
        bankTransactionRepository.save(txn);
        createTransaction(receiver, TransactionType.DEBIT, txn.getAmount(), sender.getAccountNumber(), TransactionStatus.REVERSED, "Manager reversal", null);
        createTransaction(sender, TransactionType.CREDIT, txn.getAmount(), receiver.getAccountNumber(), TransactionStatus.REVERSED, "Manager reversal", null);
        auditService.log(actor, "REVERSE_TRANSACTION", "TRANSACTION", String.valueOf(id), "Successful transaction reversed");
        return transactionMap(txn);
    }

    public List<LoanApplication> listLoans(String status) {
        return listLoans(status, null);
    }

    public List<LoanApplication> listLoans(String status, Long customerId) {
        List<LoanApplication> loans;
        if (status == null || status.isBlank()) {
            loans = loanApplicationRepository.findAll();
        } else {
            loans = loanApplicationRepository.findByStatusOrderByIdDesc(ApprovalStatus.valueOf(status.toUpperCase(Locale.ROOT)));
        }
        if (customerId == null) {
            return loans;
        }
        return loans.stream().filter(loan -> loan.getCustomer().getId().equals(customerId)).toList();
    }

    @Transactional
    public LoanApplication reviewLoan(Long id, boolean approve, BigDecimal interestRate, String actor) {
        LoanApplication loan = loanApplicationRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Loan not found"));
        loan.setStatus(approve ? ApprovalStatus.APPROVED : ApprovalStatus.REJECTED);
        loan.setInterestRate(interestRate);
        loan.setReviewedBy(actor);
        loan.setReviewedAt(LocalDateTime.now());
        loan.setDecisionNote(approve
                ? "Loan approved. Amount credited to your account."
                : "Your loan request was declined.");
        loanApplicationRepository.save(loan);

        if (approve) {
            Account targetAccount = accountRepository.findByCustomerIdOrderByIdDesc(loan.getCustomer().getId()).stream().findFirst()
                    .orElseThrow(() -> new BadRequestException("Customer has no account for disbursement"));
            targetAccount.setBalance(targetAccount.getBalance().add(loan.getAmount()));
            accountRepository.save(targetAccount);
            createTransaction(targetAccount, TransactionType.LOAN_CREDIT, loan.getAmount(), "LOAN-DISBURSEMENT", TransactionStatus.SUCCESS, "Loan approved and disbursed", null);
        }

        auditService.log(actor, approve ? "APPROVE_LOAN" : "REJECT_LOAN", "LOAN", String.valueOf(id), "interestRate=" + interestRate);
        return loan;
    }

    public List<Map<String, Object>> generateEmiSchedule(Long id, int tenureMonths) {
        LoanApplication loan = loanApplicationRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Loan not found"));
        int months = Math.max(tenureMonths, 1);
        BigDecimal principal = loan.getAmount();
        BigDecimal annualRate = loan.getInterestRate() == null ? new BigDecimal("10.50") : loan.getInterestRate();
        BigDecimal monthlyRate = annualRate.divide(new BigDecimal("1200"), 10, RoundingMode.HALF_UP);

        BigDecimal onePlusRPowerN = (BigDecimal.ONE.add(monthlyRate)).pow(months);
        BigDecimal emi = principal.multiply(monthlyRate).multiply(onePlusRPowerN)
                .divide(onePlusRPowerN.subtract(BigDecimal.ONE), 2, RoundingMode.HALF_UP);

        BigDecimal outstanding = principal;
        List<Map<String, Object>> schedule = new ArrayList<>();
        for (int month = 1; month <= months; month++) {
            BigDecimal interest = outstanding.multiply(monthlyRate).setScale(2, RoundingMode.HALF_UP);
            BigDecimal principalComponent = emi.subtract(interest).setScale(2, RoundingMode.HALF_UP);
            outstanding = outstanding.subtract(principalComponent).max(BigDecimal.ZERO).setScale(2, RoundingMode.HALF_UP);

            Map<String, Object> row = new HashMap<>();
            row.put("month", month);
            row.put("dueDate", LocalDate.now().plusMonths(month).toString());
            row.put("emi", emi);
            row.put("principal", principalComponent);
            row.put("interest", interest);
            row.put("outstanding", outstanding);
            schedule.add(row);
        }
        return schedule;
    }

    public List<CardRequest> listCards(String status) {
        if (status == null || status.isBlank()) {
            return cardRequestRepository.findAll();
        }
        return cardRequestRepository.findByStatusOrderByIdDesc(ApprovalStatus.valueOf(status.toUpperCase(Locale.ROOT)));
    }

    @Transactional
    public CardRequest reviewCard(Long id, boolean approve, String actor) {
        CardRequest card = cardRequestRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Card request not found"));
        card.setStatus(approve ? ApprovalStatus.APPROVED : ApprovalStatus.REJECTED);
        card.setReviewedBy(actor);
        card.setReviewedAt(LocalDateTime.now());
        cardRequestRepository.save(card);
        auditService.log(actor, approve ? "APPROVE_CARD" : "REJECT_CARD", "CARD", String.valueOf(id), "Card reviewed");
        return card;
    }

    public String exportCustomersCsv() {
        StringBuilder sb = new StringBuilder();
        sb.append("ID,Name,Email,Phone,Address,Status,Blocked,Frozen,KYC,Accounts\n");
        for (Customer customer : customerRepository.findAll()) {
            sb.append(customer.getId()).append(',')
                    .append(customer.getName()).append(',')
                    .append(customer.getEmail()).append(',')
                    .append(customer.getPhone()).append(',')
                    .append(customer.getAddress() == null ? "" : customer.getAddress()).append(',')
                    .append(customer.isActive()).append(',')
                    .append(customer.isBlocked()).append(',')
                    .append(customer.isFrozen()).append(',')
                    .append(customer.getKycStatus().name()).append(',')
                    .append(accountRepository.findByCustomerIdOrderByIdDesc(customer.getId()).size())
                    .append('\n');
        }
        return sb.toString();
    }

    public String exportTransactionsCsv() {
        StringBuilder sb = new StringBuilder();
        sb.append("ID,Type,Status,Amount,Date,Account,Reference,Suspicious,Reversed,FailureReason,IP\n");
        for (BankTransaction txn : bankTransactionRepository.findAllByOrderByDateDesc()) {
            sb.append(txn.getId()).append(',')
                    .append(txn.getTransactionType().name()).append(',')
                    .append(txn.getStatus() == null ? "SUCCESS" : txn.getStatus().name()).append(',')
                    .append(txn.getAmount()).append(',')
                    .append(txn.getDate()).append(',')
                    .append(txn.getAccount().getAccountNumber()).append(',')
                    .append(txn.getReferenceAccountNumber() == null ? "" : txn.getReferenceAccountNumber()).append(',')
                    .append(txn.isSuspicious()).append(',')
                    .append(txn.isReversed()).append(',')
                    .append(txn.getFailureReason() == null ? "" : txn.getFailureReason().replace(',', ' ')).append(',')
                    .append(txn.getClientIp() == null ? "" : txn.getClientIp())
                    .append('\n');
        }
        return sb.toString();
    }

    public List<ManagerAlert> listAlerts(boolean unresolvedOnly) {
        return managerAlertService.list(unresolvedOnly);
    }

    @Transactional
    public Map<String, Object> resolveAlert(Long id, String actor) {
        auditService.log(actor, "RESOLVE_ALERT", "ALERT", String.valueOf(id), "Resolved manager alert");
        return managerAlertService.resolve(id, actor);
    }

    public Map<String, Object> reportSummary() {
        LocalDateTime dayStart = LocalDate.now().atStartOfDay();
        Map<String, Object> summary = new HashMap<>();
        summary.put("totalCustomers", customerRepository.count());
        summary.put("activeCustomers", customerRepository.countByActive(true));
        summary.put("blockedCustomers", customerRepository.countByBlocked(true));
        summary.put("totalTransactions", bankTransactionRepository.count());
        summary.put("dailyTransactions", bankTransactionRepository.countByDateBetween(dayStart, LocalDateTime.now()));
        summary.put("activeAccounts", accountRepository.countByActive(true));
        summary.put("activeLoans", loanApplicationRepository.findByStatusOrderByIdDesc(ApprovalStatus.APPROVED).size()
            + loanApplicationRepository.findByStatusOrderByIdDesc(ApprovalStatus.ACTIVE).size());
        summary.put("fraudAlerts", managerAlertService.unresolvedCount());
        summary.put("dailyRevenue", calculateDailyRevenue(dayStart));
        summary.put("monthlyTransactions", getOverview().getMonthlyTransactions());
        return summary;
    }

    @Transactional
    public Map<String, String> saveSetting(String key, String value, String actor) {
        SystemSetting setting = systemSettingRepository.findBySettingKey(key).orElseGet(SystemSetting::new);
        setting.setSettingKey(key);
        setting.setSettingValue(value);
        systemSettingRepository.save(setting);
        auditService.log(actor, "UPDATE_SETTING", "SYSTEM_SETTING", key, value);
        return Map.of("key", key, "value", value);
    }

    public List<SystemSetting> listSettings() {
        return systemSettingRepository.findAll();
    }

    @Transactional
    public Map<String, Object> createStaff(AdminStaffRequest request, String actor) {
        if (adminUserRepository.findByAdminId(request.getAdminId()).isPresent()) {
            throw new BadRequestException("Admin ID already exists");
        }
        validateStrongPassword(request.getPassword());

        RoleEntity role = roleEntityRepository.findByName(AdminRoleName.valueOf(request.getRole().toUpperCase(Locale.ROOT)))
                .orElseThrow(() -> new ResourceNotFoundException("Role not found"));

        AdminUser adminUser = new AdminUser();
        adminUser.setAdminId(request.getAdminId());
        adminUser.setPassword(passwordEncoder.encode(request.getPassword()));
        adminUser.setRole(role);
        adminUser.setActive(true);
        adminUserRepository.save(adminUser);
        auditService.log(actor, "CREATE_STAFF", "ADMIN_USER", String.valueOf(adminUser.getId()), "role=" + role.getName().name());

        return Map.of("id", adminUser.getId(), "adminId", adminUser.getAdminId(), "role", role.getName().name(), "active", adminUser.isActive());
    }

    public List<Map<String, Object>> listStaff() {
        return adminUserRepository.findAll().stream().map(staff -> {
            Map<String, Object> map = new HashMap<>();
            map.put("id", staff.getId());
            map.put("adminId", staff.getAdminId());
            map.put("role", staff.getRole().getName().name());
            map.put("active", staff.isActive());
            return map;
        }).toList();
    }

    @Transactional
    public Map<String, Object> toggleStaff(Long id, boolean active, String actor) {
        AdminUser adminUser = adminUserRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Staff not found"));
        adminUser.setActive(active);
        adminUserRepository.save(adminUser);
        auditService.log(actor, active ? "ENABLE_STAFF" : "DISABLE_STAFF", "ADMIN_USER", String.valueOf(id), "active=" + active);
        return Map.of("id", adminUser.getId(), "adminId", adminUser.getAdminId(), "active", adminUser.isActive());
    }

    private Map<String, Object> customerMap(Customer customer) {
        Account account = customer.getAccount();
        Map<String, Object> map = new HashMap<>();
        map.put("id", customer.getId());
        map.put("name", customer.getName());
        map.put("email", customer.getEmail());
        map.put("phone", customer.getPhone());
        map.put("address", customer.getAddress());
        map.put("username", customer.getUser().getUsername());
        map.put("accountNumber", account == null ? null : account.getAccountNumber());
        map.put("balance", account == null ? BigDecimal.ZERO : account.getBalance());
        map.put("accountType", account == null || account.getAccountType() == null ? null : account.getAccountType().name());
        map.put("accountsCount", accountRepository.findByCustomerIdOrderByIdDesc(customer.getId()).size());
        map.put("frozen", customer.isFrozen());
        map.put("blocked", customer.isBlocked());
        map.put("active", customer.isActive());
        map.put("kycStatus", customer.getKycStatus().name());
        return map;
    }

    private Map<String, Object> accountMap(Account account) {
        Map<String, Object> map = new HashMap<>();
        map.put("id", account.getId());
        map.put("customerId", account.getCustomer().getId());
        map.put("customerName", account.getCustomer().getName());
        map.put("accountNumber", account.getAccountNumber());
        map.put("balance", account.getBalance());
        map.put("accountType", account.getAccountType().name());
        map.put("transactionLimit", account.getTransactionLimit());
        map.put("active", account.isActive());
        return map;
    }

    private Map<String, Object> transactionMap(BankTransaction txn) {
        Map<String, Object> map = new HashMap<>();
        map.put("id", txn.getId());
        map.put("type", txn.getTransactionType().name());
        map.put("status", txn.getStatus() == null ? "SUCCESS" : txn.getStatus().name());
        map.put("amount", txn.getAmount());
        map.put("date", txn.getDate().format(DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss")));
        map.put("customerId", txn.getAccount().getCustomer().getId());
        map.put("customerName", txn.getAccount().getCustomer().getName());
        map.put("accountNumber", txn.getAccount().getAccountNumber());
        map.put("reference", txn.getReferenceAccountNumber());
        map.put("suspicious", txn.isSuspicious());
        map.put("reversed", txn.isReversed());
        map.put("failureReason", txn.getFailureReason());
        map.put("clientIp", txn.getClientIp());
        return map;
    }

    private void createTransaction(Account account,
                                   TransactionType type,
                                   BigDecimal amount,
                                   String referenceAccount,
                                   TransactionStatus status,
                                   String reason,
                                   String ip) {
        BankTransaction transaction = new BankTransaction();
        transaction.setAccount(account);
        transaction.setTransactionType(type);
        transaction.setStatus(status);
        transaction.setAmount(amount);
        transaction.setReferenceAccountNumber(referenceAccount);
        transaction.setDate(LocalDateTime.now());
        transaction.setFailureReason(reason);
        transaction.setClientIp(ip);
        bankTransactionRepository.save(transaction);
    }

    private BigDecimal calculateDailyRevenue(LocalDateTime dayStart) {
        BigDecimal revenue = BigDecimal.ZERO;
        List<BankTransaction> today = bankTransactionRepository.searchAdvanced(TransactionStatus.SUCCESS, dayStart, LocalDateTime.now(), null, null, null);
        for (BankTransaction transaction : today) {
            if (transaction.getTransactionType() == TransactionType.DEBIT) {
                BigDecimal fee = transaction.getAmount().multiply(new BigDecimal("0.0025")).setScale(2, RoundingMode.HALF_UP);
                revenue = revenue.add(fee);
            }
        }
        return revenue;
    }

    private void validateStrongPassword(String password) {
        if (password == null || !password.matches("^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[^A-Za-z0-9]).{8,}$")) {
            throw new BadRequestException("Password must be at least 8 chars with upper/lower/number/special character");
        }
    }
}
