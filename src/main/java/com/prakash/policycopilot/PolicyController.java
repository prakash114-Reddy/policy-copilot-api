package com.prakash.policycopilot;

import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/policies")
public class PolicyController {

    private final PolicyDocumentService policyDocumentService;

    public PolicyController(PolicyDocumentService policyDocumentService) {
        this.policyDocumentService = policyDocumentService;
    }

    @GetMapping
    public List<PolicyDocumentService.PolicySection> getPolicies(
            @RequestParam(name = "q", required = false) String query
    ) {
        return policyDocumentService.search(query);
    }
}
