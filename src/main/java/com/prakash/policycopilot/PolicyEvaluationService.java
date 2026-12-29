package com.prakash.policycopilot;

import java.math.BigDecimal;
import java.util.Locale;
import org.springframework.stereotype.Service;

@Service
public class PolicyEvaluationService {

    private static final BigDecimal MEAL_SOFT_LIMIT = new BigDecimal("1500.00");
    private static final BigDecimal HOTEL_SOFT_LIMIT = new BigDecimal("8000.00");
    private static final BigDecimal HARD_CEILING = new BigDecimal("50000.00");

    public PolicyVerdict evaluate(String category, BigDecimal amount, String description) {
        String normalizedCategory = category == null ? "" : category.trim().toUpperCase(Locale.ROOT);
        String normalizedDesc = description == null ? "" : description.trim().toLowerCase(Locale.ROOT);

        if (normalizedDesc.contains("alcohol") || normalizedDesc.contains("casino") || normalizedDesc.contains("liquor")) {
            return PolicyVerdict.violation(
                    "Non-reimbursable item detected in description.",
                    "Expense Policy §3.4 (Prohibited Items)"
            );
        }

        if (amount.compareTo(HARD_CEILING) > 0) {
            return PolicyVerdict.flagged(
                    "Amount exceeds the ₹50,000 single-claim threshold; requires finance director sign-off.",
                    "Expense Policy §2.1 (Approval Thresholds)"
            );
        }

        return switch (normalizedCategory) {
            case "MEALS", "MEAL" -> amount.compareTo(MEAL_SOFT_LIMIT) > 0
                    ? PolicyVerdict.flagged(
                            "Meal claim exceeds ₹1,500 daily guideline.",
                            "Travel Policy §4.2 (Meals)"
                    )
                    : PolicyVerdict.compliant(
                            "Within daily meal allowance.",
                            "Travel Policy §4.2 (Meals)"
                    );
            case "HOTEL", "LODGING" -> amount.compareTo(HOTEL_SOFT_LIMIT) > 0
                    ? PolicyVerdict.flagged(
                            "Lodging claim exceeds ₹8,000/night guideline.",
                            "Travel Policy §4.1 (Accommodation)"
                    )
                    : PolicyVerdict.compliant(
                            "Within nightly lodging allowance.",
                            "Travel Policy §4.1 (Accommodation)"
                    );
            default -> PolicyVerdict.flagged(
                    "Category '" + normalizedCategory + "' requires manual policy/RAG review.",
                    "Expense Policy §1.3 (General Review)"
            );
        };
    }
}
