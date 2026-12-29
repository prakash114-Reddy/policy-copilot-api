package com.prakash.policycopilot;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/policies")
public class PolicyController {

    private final PolicyDocumentService policyDocumentService;
    private final PolicyCopilotAiService policyCopilotAiService;

    public PolicyController(
            PolicyDocumentService policyDocumentService,
            PolicyCopilotAiService policyCopilotAiService
    ) {
        this.policyDocumentService = policyDocumentService;
        this.policyCopilotAiService = policyCopilotAiService;
    }

    public record AskRequest(@NotBlank String question) {
    }

    @GetMapping
    public List<PolicyDocumentService.PolicySection> getPolicies(
            @RequestParam(name = "q", required = false) String query
    ) {
        return policyDocumentService.search(query);
    }

    @PostMapping("/ask")
    public PolicyCopilotAiService.PolicyAskResponse ask(@Valid @RequestBody AskRequest request) {
        return policyCopilotAiService.askPolicy(request.question());
    }
}
