package com.prakash.policycopilot;

public record PolicyVerdict(
        String verdict,
        String reason,
        String citation
) {
    public static PolicyVerdict compliant(String reason, String citation) {
        return new PolicyVerdict("COMPLIANT", reason, citation);
    }

    public static PolicyVerdict flagged(String reason, String citation) {
        return new PolicyVerdict("FLAGGED", reason, citation);
    }

    public static PolicyVerdict violation(String reason, String citation) {
        return new PolicyVerdict("VIOLATION", reason, citation);
    }
}
