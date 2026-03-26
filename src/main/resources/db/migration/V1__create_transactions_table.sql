-- Таблица транзакций
CREATE TABLE IF NOT EXISTS transactions (
    id BIGSERIAL PRIMARY KEY,
    transaction_id VARCHAR(50) NOT NULL UNIQUE,
    from_account_id BIGINT NOT NULL,
    to_account_id BIGINT NOT NULL,
    amount DECIMAL(19,2) NOT NULL,
    currency VARCHAR(3) NOT NULL DEFAULT 'RUB',
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    type VARCHAR(20) NOT NULL,
    description TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    completed_at TIMESTAMP,
    error_message TEXT
);

-- Таблица истории статусов транзакций (аудит)
CREATE TABLE IF NOT EXISTS transaction_status_history (
    id BIGSERIAL PRIMARY KEY,
    transaction_id BIGINT NOT NULL,
    old_status VARCHAR(20),
    new_status VARCHAR(20) NOT NULL,
    changed_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    reason TEXT
);

-- Индексы для быстрого поиска
CREATE INDEX IF NOT EXISTS idx_transactions_from_account ON transactions(from_account_id);
CREATE INDEX IF NOT EXISTS idx_transactions_to_account ON transactions(to_account_id);
CREATE INDEX IF NOT EXISTS idx_transactions_status ON transactions(status);
CREATE INDEX IF NOT EXISTS idx_transactions_created_at ON transactions(created_at);
CREATE INDEX IF NOT EXISTS idx_transactions_type ON transactions(type);

-- Индексы для истории
CREATE INDEX IF NOT EXISTS idx_status_history_transaction ON transaction_status_history(transaction_id);
CREATE INDEX IF NOT EXISTS idx_status_history_changed_at ON transaction_status_history(changed_at);

-- Внешний ключ для связи с историей
ALTER TABLE transaction_status_history 
    ADD CONSTRAINT fk_transaction_status_history_transaction 
    FOREIGN KEY (transaction_id) 
    REFERENCES transactions(id) 
    ON DELETE CASCADE;
