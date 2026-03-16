package com.alibank.banking.service;

import com.alibank.banking.dto.CreateCustomerRequest;
import com.alibank.banking.dto.CustomerResponse;
import com.alibank.banking.dto.TransactionResponse;
import com.alibank.banking.entity.Account;
import com.alibank.banking.entity.BankTransaction;
import com.alibank.banking.entity.Customer;
import com.alibank.banking.entity.User;
import com.alibank.banking.enums.AccountType;
import com.alibank.banking.enums.Role;
import com.alibank.banking.exception.BadRequestException;
import com.alibank.banking.repository.AccountRepository;
import com.alibank.banking.repository.BankTransactionRepository;
import com.alibank.banking.repository.CustomerRepository;
import com.alibank.banking.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

@Service
public class AdminService {

    private final UserRepository userRepository;
    private final CustomerRepository customerRepository;
    private final AccountRepository accountRepository;
    private final BankTransactionRepository transactionRepository;
    private final PasswordEncoder passwordEncoder;
    private final AccountNumberGenerator accountNumberGenerator;
    private final DateTimeFormatter dateTimeFormatter;

    public AdminService(UserRepository userRepository,
                        CustomerRepository customerRepository,
                        AccountRepository accountRepository,
                        BankTransactionRepository transactionRepository,
                        PasswordEncoder passwordEncoder,
                        AccountNumberGenerator accountNumberGenerator,
                        @Value("${app.date.format:dd-MM-yyyy HH:mm:ss}") String dateFormat) {
        this.userRepository = userRepository;
        this.customerRepository = customerRepository;
        this.accountRepository = accountRepository;
        this.transactionRepository = transactionRepository;
        this.passwordEncoder = passwordEncoder;
        this.accountNumberGenerator = accountNumberGenerator;
        this.dateTimeFormatter = DateTimeFormatter.ofPattern(dateFormat);
    }

    @Transactional
    public CustomerResponse createCustomer(CreateCustomerRequest request) {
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
        customer.setUser(user);
        customer = customerRepository.save(customer);

        Account account = new Account();
        account.setAccountNumber(accountNumberGenerator.generate());
        account.setBalance(request.getInitialBalance());
        account.setAccountType(parseAccountType(request.getAccountType()));
        account.setCustomer(customer);
        account = accountRepository.save(account);

        return mapCustomer(customer, account);
    }

    public List<CustomerResponse> getAllCustomers(String query) {
        List<Customer> customers;
        if (query == null || query.isBlank()) {
            customers = customerRepository.findAll();
        } else {
            customers = customerRepository.findByNameContainingIgnoreCaseOrEmailContainingIgnoreCaseOrPhoneContainingIgnoreCase(
                    query, query, query
            );
        }

        return customers.stream()
                .map(customer -> mapCustomer(customer, customer.getAccount()))
                .sorted(Comparator.comparing(CustomerResponse::getId))
                .toList();
    }

    public List<TransactionResponse> getAllTransactions(String query) {
        List<BankTransaction> transactions = transactionRepository.findAllByOrderByDateDesc();
        if (query == null || query.isBlank()) {
            return transactions.stream().map(this::mapTransaction).toList();
        }

        String normalized = query.toLowerCase(Locale.ROOT);
        return transactions.stream()
                .filter(transaction -> {
                    String accountNumber = transaction.getAccount().getAccountNumber();
                    String ref = transaction.getReferenceAccountNumber() == null ? "" : transaction.getReferenceAccountNumber();
                    String type = transaction.getTransactionType().name();
                    return accountNumber.toLowerCase(Locale.ROOT).contains(normalized)
                            || ref.toLowerCase(Locale.ROOT).contains(normalized)
                            || type.toLowerCase(Locale.ROOT).contains(normalized);
                })
                .map(this::mapTransaction)
                .toList();
    }

    private CustomerResponse mapCustomer(Customer customer, Account account) {
        CustomerResponse response = new CustomerResponse();
        response.setId(customer.getId());
        response.setName(customer.getName());
        response.setEmail(customer.getEmail());
        response.setPhone(customer.getPhone());
        response.setUsername(customer.getUser().getUsername());
        response.setAccountNumber(account != null ? account.getAccountNumber() : null);
        response.setBalance(account != null ? account.getBalance() : null);
        response.setAccountType(account != null && account.getAccountType() != null ? account.getAccountType().name() : null);
        return response;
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

    private AccountType parseAccountType(String accountType) {
        if (accountType == null || accountType.isBlank()) {
            return AccountType.SAVINGS;
        }
        try {
            return AccountType.valueOf(accountType.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException ex) {
            throw new BadRequestException("Invalid account type. Use SAVINGS or CURRENT");
        }
    }
}
