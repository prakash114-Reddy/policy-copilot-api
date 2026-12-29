package com.prakash.policycopilot;

import com.prakash.policycopilot.ExpenseClaimController.CreateExpenseRequest;
import java.util.List;
import java.util.Set;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ExpenseClaimService {

    private static final Set<String> ALLOWED_STATUSES = Set.of("SUBMITTED", "APPROVED", "REJECTED");

    private final ExpenseClaimRepository repository;

    public ExpenseClaimService(ExpenseClaimRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public ExpenseClaim createClaim(CreateExpenseRequest request) {
        String normalizedEmail = request.employeeEmail().trim().toLowerCase();
        String normalizedCategory = request.category().trim().toUpperCase();
        ExpenseClaim claim = new ExpenseClaim(normalizedEmail, request.amount(), normalizedCategory);
        return repository.save(claim);
    }

    @Transactional(readOnly = true)
    public List<ExpenseClaim> listClaims() {
        return repository.findAll();
    }

    @Transactional(readOnly = true)
    public ExpenseClaim getClaim(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Expense claim not found: " + id));
    }

    @Transactional
    public ExpenseClaim updateStatus(Long id, String status) {
        String normalizedStatus = status == null ? "" : status.trim().toUpperCase();
        if (!ALLOWED_STATUSES.contains(normalizedStatus)) {
            throw new IllegalArgumentException(
                    "Invalid status '" + status + "'. Allowed: SUBMITTED, APPROVED, REJECTED");
        }
        ExpenseClaim claim = getClaim(id);
        claim.updateStatus(normalizedStatus);
        return repository.save(claim);
    }
}
