package com.prakash.policycopilot;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class PolicyEvaluationServiceTest {

    private final PolicyEvaluationService service = new PolicyEvaluationService();

    @Test
    void compliantMealWithinLimit() {
        PolicyVerdict verdict = service.evaluate("MEALS", new BigDecimal("950.00"), "Lunch with client");

        assertEquals("COMPLIANT", verdict.verdict());
        assertEquals("Travel Policy §4.2 (Meals)", verdict.citation());
    }

    @Test
    void flaggedHotelAboveSoftLimit() {
        PolicyVerdict verdict = service.evaluate("HOTEL", new BigDecimal("11200.00"), "Conference stay");

        assertEquals("FLAGGED", verdict.verdict());
        assertEquals("Travel Policy §4.1 (Accommodation)", verdict.citation());
    }

    @Test
    void violationOnProhibitedDescription() {
        PolicyVerdict verdict = service.evaluate("MEALS", new BigDecimal("2400.00"), "Dinner with alcohol");

        assertEquals("VIOLATION", verdict.verdict());
        assertEquals("Expense Policy §3.4 (Prohibited Items)", verdict.citation());
    }
}
