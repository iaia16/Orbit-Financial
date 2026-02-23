CREATE TABLE users (
    id SERIAL PRIMARY KEY,
    username VARCHAR(50) UNIQUE NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    role VARCHAR(20) NOT NULL,
    status VARCHAR(20) DEFAULT 'ACTIVE'
);

CREATE TABLE accounts (
    id SERIAL PRIMARY KEY,
    user_id INT NOT NULL,
    account_number VARCHAR(50) UNIQUE NOT NULL,
    balance DECIMAL(15, 2) DEFAULT 0.00,
    CONSTRAINT fk_accounts_users FOREIGN KEY (user_id) REFERENCES users(id)
);

CREATE TABLE transactions (
    id SERIAL PRIMARY KEY,
    timestamp TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    description VARCHAR(255)
);

CREATE TABLE transaction_entries (
    id SERIAL PRIMARY KEY,
    transaction_id INT NOT NULL,
    account_id INT NOT NULL,
    amount DECIMAL(15, 2) NOT NULL,
    entry_type VARCHAR(10) NOT NULL,
    CONSTRAINT fk_entries_transaction FOREIGN KEY (transaction_id) REFERENCES transactions(id),
    CONSTRAINT fk_entries_account FOREIGN KEY (account_id) REFERENCES accounts(id)
);

INSERT INTO users (username, password_hash, role, status) VALUES 
('admin', '$2a$10$yibJEUkwXTKTrQD3XaCeVOGm7oYVYLIJSyrI3.WG/V/nOllKbrRGK', 'ADMIN', 'ACTIVE'),
('client', '$2a$10$AK7qsHwz51xz35ErrHggceJ4WSkExkA1Rlvc9ea/HCAuk0uAOp/L6', 'CLIENT', 'ACTIVE');