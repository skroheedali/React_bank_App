package com.alibank.banking.config;

import com.alibank.banking.entity.Account;
import com.alibank.banking.entity.AdminUser;
import com.alibank.banking.entity.Customer;
import com.alibank.banking.entity.RoleEntity;
import com.alibank.banking.entity.SystemSetting;
import com.alibank.banking.enums.AccountType;
import com.alibank.banking.enums.AdminRoleName;
import com.alibank.banking.entity.User;
import com.alibank.banking.enums.Role;
import com.alibank.banking.repository.AdminUserRepository;
import com.alibank.banking.repository.AccountRepository;
import com.alibank.banking.repository.CustomerRepository;
import com.alibank.banking.repository.RoleEntityRepository;
import com.alibank.banking.repository.SystemSettingRepository;
import com.alibank.banking.repository.UserRepository;
import com.alibank.banking.service.AccountNumberGenerator;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final CustomerRepository customerRepository;
    private final AccountRepository accountRepository;
    private final PasswordEncoder passwordEncoder;
    private final AccountNumberGenerator accountNumberGenerator;
    private final RoleEntityRepository roleEntityRepository;
    private final AdminUserRepository adminUserRepository;
    private final SystemSettingRepository systemSettingRepository;

    public DataSeeder(UserRepository userRepository,
                      CustomerRepository customerRepository,
                      AccountRepository accountRepository,
                      PasswordEncoder passwordEncoder,
                      AccountNumberGenerator accountNumberGenerator,
                      RoleEntityRepository roleEntityRepository,
                      AdminUserRepository adminUserRepository,
                      SystemSettingRepository systemSettingRepository) {
        this.userRepository = userRepository;
        this.customerRepository = customerRepository;
        this.accountRepository = accountRepository;
        this.passwordEncoder = passwordEncoder;
        this.accountNumberGenerator = accountNumberGenerator;
        this.roleEntityRepository = roleEntityRepository;
        this.adminUserRepository = adminUserRepository;
        this.systemSettingRepository = systemSettingRepository;
    }

    @Override
    public void run(String... args) {
        seedAdmin();
        seedSecondaryAdmin();
        seedInternalRolesAndUsers();
        seedInternalSettings();
        seedCustomer("Customer One", "customer1@alibank.com", "9876543210", "customer1", "pass123", new BigDecimal("10000.00"));
        seedCustomer("Customer Two", "customer2@alibank.com", "9876543211", "customer2", "pass123", new BigDecimal("5000.00"));
    }

    private void seedAdmin() {
        User admin = userRepository.findByUsername("admin").orElseGet(User::new);
        admin.setUsername("admin");
        admin.setPassword(passwordEncoder.encode("admin123"));
        admin.setRole(Role.ADMIN);
        userRepository.save(admin);
    }

    private void seedSecondaryAdmin() {
        User admin = userRepository.findByUsername("admin1").orElseGet(User::new);
        admin.setUsername("admin1");
        admin.setPassword(passwordEncoder.encode("admin123"));
        admin.setRole(Role.ADMIN);
        userRepository.save(admin);
    }

    private void seedCustomer(String name, String email, String phone, String username, String rawPassword, BigDecimal initialBalance) {
        User user = userRepository.findByUsername(username).orElseGet(User::new);
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(rawPassword));
        user.setRole(Role.CUSTOMER);
        user = userRepository.save(user);

        if (customerRepository.findByUserUsername(username).isPresent()) {
            return;
        }

        Customer customer = new Customer();
        customer.setName(name);
        customer.setEmail(email);
        customer.setPhone(phone);
        customer.setUser(user);
        customer = customerRepository.save(customer);

        Account account = new Account();
        account.setCustomer(customer);
        account.setAccountNumber(accountNumberGenerator.generate());
        account.setBalance(initialBalance);
        account.setAccountType(AccountType.SAVINGS);
        accountRepository.save(account);
    }

    private void seedInternalRolesAndUsers() {
        RoleEntity superAdminRole = roleEntityRepository.findByName(AdminRoleName.SUPER_ADMIN)
                .orElseGet(() -> {
                    RoleEntity role = new RoleEntity();
                    role.setName(AdminRoleName.SUPER_ADMIN);
                    return roleEntityRepository.save(role);
                });

        RoleEntity managerRole = roleEntityRepository.findByName(AdminRoleName.MANAGER)
                .orElseGet(() -> {
                    RoleEntity role = new RoleEntity();
                    role.setName(AdminRoleName.MANAGER);
                    return roleEntityRepository.save(role);
                });

        RoleEntity auditorRole = roleEntityRepository.findByName(AdminRoleName.AUDITOR)
                .orElseGet(() -> {
                    RoleEntity role = new RoleEntity();
                    role.setName(AdminRoleName.AUDITOR);
                    return roleEntityRepository.save(role);
                });

        upsertAdminUser("superadmin", "SuperAdmin@123", superAdminRole);
        upsertAdminUser("manager1", "Manager@123", managerRole);
        upsertAdminUser("auditor1", "Auditor@123", auditorRole);
    }

    private void upsertAdminUser(String adminId, String rawPassword, RoleEntity roleEntity) {
        AdminUser user = adminUserRepository.findByAdminId(adminId).orElseGet(AdminUser::new);
        user.setAdminId(adminId);
        user.setPassword(passwordEncoder.encode(rawPassword));
        user.setRole(roleEntity);
        user.setActive(true);
        user.setFailedAttempts(0);
        user.setLockedUntil(null);
        user.setOtpCode(null);
        user.setOtpExpiry(null);
        user.setOtpSessionToken(null);
        adminUserRepository.save(user);
    }

    private void seedInternalSettings() {
        upsertSetting("TRANSFER_LIMIT", "250000");
        upsertSetting("LOCK_AFTER_ATTEMPTS", "3");
        upsertSetting("HIGH_VALUE_THRESHOLD", "100000");
    }

    private void upsertSetting(String key, String value) {
        SystemSetting setting = systemSettingRepository.findBySettingKey(key).orElseGet(SystemSetting::new);
        setting.setSettingKey(key);
        setting.setSettingValue(value);
        systemSettingRepository.save(setting);
    }
}
