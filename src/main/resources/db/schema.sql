CREATE TABLE IF NOT EXISTS users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(100) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    role VARCHAR(20) NOT NULL,
    mpin VARCHAR(4),
    notifications_enabled BIT NOT NULL DEFAULT 1,
    card_blocked BIT NOT NULL DEFAULT 0,
    loan_type VARCHAR(30),
    loan_status VARCHAR(30),
    loan_outstanding DECIMAL(19,2),
    loan_emi DECIMAL(19,2)
);

CREATE TABLE IF NOT EXISTS customer (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(150) NOT NULL,
    email VARCHAR(150) NOT NULL UNIQUE,
    phone VARCHAR(30) NOT NULL,
    user_id BIGINT NOT NULL UNIQUE,
    CONSTRAINT fk_customer_user FOREIGN KEY (user_id) REFERENCES users(id)
);

CREATE TABLE IF NOT EXISTS account (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    account_number VARCHAR(20) NOT NULL UNIQUE,
    balance DECIMAL(19,2) NOT NULL,
    account_type VARCHAR(20) NOT NULL,
    transaction_limit DECIMAL(19,2) NOT NULL DEFAULT 500000.00,
    is_active BIT NOT NULL DEFAULT 1,
    customer_id BIGINT NOT NULL,
    CONSTRAINT fk_account_customer FOREIGN KEY (customer_id) REFERENCES customer(id)
);

CREATE TABLE IF NOT EXISTS `transaction` (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    transaction_type VARCHAR(20) NOT NULL,
    status VARCHAR(20) NOT NULL,
    amount DECIMAL(19,2) NOT NULL,
    date DATETIME NOT NULL,
    account_id BIGINT NOT NULL,
    reference_account_number VARCHAR(20),
    failure_reason VARCHAR(500),
    client_ip VARCHAR(100),
    CONSTRAINT fk_transaction_account FOREIGN KEY (account_id) REFERENCES account(id)
);

CREATE TABLE IF NOT EXISTS beneficiary (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nickname VARCHAR(100) NOT NULL,
    account_number VARCHAR(20) NOT NULL,
    customer_id BIGINT NOT NULL,
    CONSTRAINT fk_beneficiary_customer FOREIGN KEY (customer_id) REFERENCES customer(id)
);

CREATE TABLE IF NOT EXISTS roles (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(30) NOT NULL UNIQUE
);

CREATE TABLE IF NOT EXISTS admin_users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    admin_id VARCHAR(100) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    role_id BIGINT NOT NULL,
    is_active BIT NOT NULL DEFAULT 1,
    failed_attempts INT NOT NULL DEFAULT 0,
    locked_until DATETIME NULL,
    otp_code VARCHAR(10) NULL,
    otp_expiry DATETIME NULL,
    otp_session_token VARCHAR(100) NULL,
    CONSTRAINT fk_admin_role FOREIGN KEY (role_id) REFERENCES roles(id)
);

CREATE TABLE IF NOT EXISTS loans (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    customer_id BIGINT NOT NULL,
    loan_type VARCHAR(50) NOT NULL,
    amount DECIMAL(19,2) NOT NULL,
    duration_months INT NULL,
    requested_customer_id VARCHAR(60) NULL,
    income DECIMAL(19,2) NULL,
    purpose VARCHAR(500) NULL,
    status VARCHAR(20) NOT NULL,
    interest_rate DECIMAL(10,2) NULL,
    decision_note VARCHAR(500) NULL,
    reviewed_by VARCHAR(100) NULL,
    reviewed_at DATETIME NULL,
    created_at DATETIME NULL,
    CONSTRAINT fk_loan_customer FOREIGN KEY (customer_id) REFERENCES customer(id)
);

CREATE TABLE IF NOT EXISTS cards (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    customer_id BIGINT NOT NULL,
    card_type VARCHAR(30) NOT NULL,
    status VARCHAR(20) NOT NULL,
    reviewed_by VARCHAR(100) NULL,
    reviewed_at DATETIME NULL,
    CONSTRAINT fk_card_customer FOREIGN KEY (customer_id) REFERENCES customer(id)
);

CREATE TABLE IF NOT EXISTS audit_logs (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    actor VARCHAR(100) NOT NULL,
    action VARCHAR(100) NOT NULL,
    target_type VARCHAR(100) NULL,
    target_id VARCHAR(100) NULL,
    details VARCHAR(1000) NULL,
    created_at DATETIME NOT NULL
);

CREATE TABLE IF NOT EXISTS system_settings (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    setting_key VARCHAR(100) NOT NULL UNIQUE,
    setting_value VARCHAR(255) NOT NULL
);

CREATE TABLE IF NOT EXISTS manager_alerts (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    type VARCHAR(60) NOT NULL,
    severity VARCHAR(20) NOT NULL,
    title VARCHAR(200) NOT NULL,
    message VARCHAR(1000) NOT NULL,
    customer_id BIGINT NULL,
    account_number VARCHAR(20) NULL,
    transaction_id BIGINT NULL,
    is_resolved BIT NOT NULL DEFAULT 0,
    resolved_by VARCHAR(100) NULL,
    resolved_at DATETIME NULL,
    created_at DATETIME NOT NULL
);

ALTER TABLE customer ADD COLUMN IF NOT EXISTS is_frozen BIT NOT NULL DEFAULT 0;
ALTER TABLE customer ADD COLUMN IF NOT EXISTS kyc_status VARCHAR(20) NOT NULL DEFAULT 'PENDING';
ALTER TABLE customer ADD COLUMN IF NOT EXISTS address VARCHAR(300) NULL;
ALTER TABLE customer ADD COLUMN IF NOT EXISTS is_blocked BIT NOT NULL DEFAULT 0;
ALTER TABLE customer ADD COLUMN IF NOT EXISTS is_active BIT NOT NULL DEFAULT 1;

ALTER TABLE `transaction` ADD COLUMN IF NOT EXISTS is_suspicious BIT NOT NULL DEFAULT 0;
ALTER TABLE `transaction` ADD COLUMN IF NOT EXISTS is_reversed BIT NOT NULL DEFAULT 0;
ALTER TABLE `transaction` ADD COLUMN IF NOT EXISTS failure_reason VARCHAR(500) NULL;
ALTER TABLE `transaction` ADD COLUMN IF NOT EXISTS client_ip VARCHAR(100) NULL;

ALTER TABLE account ADD COLUMN IF NOT EXISTS transaction_limit DECIMAL(19,2) NOT NULL DEFAULT 500000.00;
ALTER TABLE account ADD COLUMN IF NOT EXISTS is_active BIT NOT NULL DEFAULT 1;

ALTER TABLE loans ADD COLUMN IF NOT EXISTS duration_months INT NULL;
ALTER TABLE loans ADD COLUMN IF NOT EXISTS requested_customer_id VARCHAR(60) NULL;
ALTER TABLE loans ADD COLUMN IF NOT EXISTS income DECIMAL(19,2) NULL;
ALTER TABLE loans ADD COLUMN IF NOT EXISTS purpose VARCHAR(500) NULL;
ALTER TABLE loans ADD COLUMN IF NOT EXISTS decision_note VARCHAR(500) NULL;
ALTER TABLE loans ADD COLUMN IF NOT EXISTS created_at DATETIME NULL;
