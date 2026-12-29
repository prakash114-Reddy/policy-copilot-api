ALTER TABLE expense_claims
    ADD COLUMN description VARCHAR(500),
    ADD COLUMN policy_verdict VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    ADD COLUMN policy_reason VARCHAR(500),
    ADD COLUMN policy_citation VARCHAR(120);
