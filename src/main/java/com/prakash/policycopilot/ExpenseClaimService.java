package com.prakash.policycopilot;

import java.util.List;
import java.util.Locale;
import java.util.Set;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ExpenseClaimService {

    private static final Set<String> ALLOWED_STATUSES = Set.of("SUBMITTED", "APPROVED", "REJECTED");

    private final ExpenseClaimRepository repository;
    private final PolicyEvaluationService policyEvaluationService;

    public ExpenseClaimService(
            ExpenseClaimRepository repository,
            PolicyEvaluationService policyEvaluationService
    ) {
        this.repository = repository;
        this.policyEvaluationService = policyEvaluationService;
    }

    @Transactional
    public ExpenseClaim createClaim(ExpenseClaimController.CreateExpenseRequest request) {
        ExpenseClaim claim = new ExpenseClaim(
                request.employeeEmail(),
                request.amount(),
                request.category(),
                request.description()
        );
        PolicyVerdict verdict = policyEvaluationService.evaluate(
                request.category(),
                request.amount(),
                request.description()
        );
        claim.applyPolicyVerdict(verdict);
        return repository.save(claim);
    }

    public List<ExpenseClaim> listClaims() {
        return repository.findAll();
    }

    public ExpenseClaim getClaim(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Expense claim not found: " + id));
    }

    @Transactional
    public ExpenseClaim updateStatus(Long id, String status) {
        String normalized = status.trim().toUpperCase(Locale.ROOT);
        if (!ALLOWED_STATUSES.contains(normalized)) {
            throw new IllegalArgumentException("Invalid status: " + status);
        }
        ExpenseClaim claim = getClaim(id);
        claim.updateStatus(normalized);
        return repository.save(claim);
    }
}
