package com.prakash.policycopilot;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.util.List;
import org.junit.jupiter.api.Test;

class PolicyDocumentServiceTest {

    @Test
    void loadsAllSectionsAndSearchesByKeyword() throws IOException {
        PolicyDocumentService service = new PolicyDocumentService();
        service.loadPolicyDocument();

        assertEquals(5, service.getAllSections().size());

        List<PolicyDocumentService.PolicySection> hits = service.search("alcohol");
        assertEquals(1, hits.size());
        assertTrue(hits.getFirst().heading().contains("§3.4"));
    }
}
