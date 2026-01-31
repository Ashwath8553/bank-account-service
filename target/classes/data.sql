-- Sample data for bank-account-service
-- Two accounts and several transactions

INSERT INTO accounts (id, account_number, account_holder_name, balance, account_type, created_at) VALUES
(1, 'ACCT-000000000001', 'Alice Johnson', 1500.00, 'SAVINGS', '2026-01-01 10:00:00'),
(2, 'ACCT-000000000002', 'Bob Smith', 500.00, 'CURRENT', '2026-01-02 11:30:00');

INSERT INTO transactions (id, account_id, amount, transaction_type, transaction_time) VALUES
(1, 1, 1000.00, 'DEPOSIT', '2026-01-01 10:00:00'),
(2, 1, 500.00, 'DEPOSIT', '2026-01-05 09:15:00'),
(3, 2, 500.00, 'DEPOSIT', '2026-01-02 11:30:00'),
(4, 2, 100.00, 'WITHDRAW', '2026-01-10 14:20:00');
