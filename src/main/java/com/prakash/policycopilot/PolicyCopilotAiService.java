package com.prakash.policycopilot;

import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class PolicyCopilotAiService {

    public record PolicyAskRequest(String question) {
    }

    public record PolicyAskResponse(
            String question,
            String answer,
            List<String> citations,
            String mode
    ) {
    }

    private final PolicyDocumentService policyDocumentService;

    public PolicyCopilotAiService(PolicyDocumentService policyDocumentService) {
        this.policyDocumentService = policyDocumentService;
    }

    public PolicyAskResponse askPolicy(String question) {
        String safeQuestion = question == null ? "" : question.trim();
        List<PolicyDocumentService.PolicySection> matches = policyDocumentService.search(safeQuestion);
        if (matches.isEmpty()) {
            matches = policyDocumentService.getAllSections();
        }

        List<String> citations = matches.stream()
                .limit(3)
                .map(PolicyDocumentService.PolicySection::heading)
                .toList();

        String groundedContext = matches.stream()
                .limit(3)
                .map(s -> "- " + s.heading() + ": " + s.content())
                .reduce("", (a, b) -> a + "\n" + b)
                .trim();

        String answer = "Based on the retrieved policy sections, here is the grounded guidance:\n" + groundedContext;
        return new PolicyAskResponse(safeQuestion, answer, citations, "RETRIEVAL_GROUNDED_FALLBACK");
    }
}
