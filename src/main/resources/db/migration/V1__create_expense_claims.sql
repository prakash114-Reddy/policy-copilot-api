CREATE TABLE IF NOT EXISTS expense_claims (
    id BIGSERIAL PRIMARY KEY,
    employee_email VARCHAR(255) NOT NULL,
    amount NUMERIC(12, 2) NOT NULL,
    category VARCHAR(100) NOT NULL,
    status VARCHAR(32) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);
