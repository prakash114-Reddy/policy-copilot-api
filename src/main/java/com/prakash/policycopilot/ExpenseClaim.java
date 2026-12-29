package com.prakash.policycopilot;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "expense_claims")
public class ExpenseClaim {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String employeeEmail;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal amount;

    @Column(nullable = false, length = 80)
    private String category;

    @Column(length = 500)
    private String description;

    @Column(nullable = false, length = 20)
    private String status = "SUBMITTED";

    @Column(nullable = false, length = 20)
    private String policyVerdict = "PENDING";

    @Column(length = 500)
    private String policyReason;

    @Column(length = 120)
    private String policyCitation;

    @Column(nullable = false, updatable = false)
    private Instant createdAt = Instant.now();

    protected ExpenseClaim() {
    }

    public ExpenseClaim(String employeeEmail, BigDecimal amount, String category) {
        this(employeeEmail, amount, category, null);
    }

    public ExpenseClaim(String employeeEmail, BigDecimal amount, String category, String description) {
        this.employeeEmail = employeeEmail;
        this.amount = amount;
        this.category = category;
        this.description = description;
    }

    public Long getId() {
        return id;
    }

    public String getEmployeeEmail() {
        return employeeEmail;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public String getCategory() {
        return category;
    }

    public String getDescription() {
        return description;
    }

    public String getStatus() {
        return status;
    }

    public String getPolicyVerdict() {
        return policyVerdict;
    }

    public String getPolicyReason() {
        return policyReason;
    }

    public String getPolicyCitation() {
        return policyCitation;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void updateStatus(String status) {
        this.status = status;
    }

    public void applyPolicyVerdict(PolicyVerdict verdict) {
        this.policyVerdict = verdict.verdict();
        this.policyReason = verdict.reason();
        this.policyCitation = verdict.citation();
    }
}
