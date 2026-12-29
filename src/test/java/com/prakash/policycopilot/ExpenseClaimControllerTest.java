package com.prakash.policycopilot;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(ExpenseClaimController.class)
class ExpenseClaimControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ExpenseClaimService service;

    @Test
    void createReturns201WithPolicyVerdict() throws Exception {
        ExpenseClaim claim = new ExpenseClaim("dev@company.com", new BigDecimal("950.00"), "MEALS", "Client lunch");
        claim.applyPolicyVerdict(PolicyVerdict.compliant("Within daily meal allowance.", "Travel Policy §4.2 (Meals)"));
        when(service.createClaim(any())).thenReturn(claim);

        mockMvc.perform(post("/api/v1/expenses")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "employeeEmail": "dev@company.com",
                                  "amount": 950.00,
                                  "category": "MEALS",
                                  "description": "Client lunch"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.policyVerdict").value("COMPLIANT"))
                .andExpect(jsonPath("$.policyCitation").value("Travel Policy §4.2 (Meals)"));
    }

    @Test
    void createReturns400ForInvalidPayload() throws Exception {
        mockMvc.perform(post("/api/v1/expenses")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "employeeEmail": "not-an-email",
                                  "amount": -10,
                                  "category": ""
                                }
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getByIdReturns404WhenMissing() throws Exception {
        when(service.getClaim(99L)).thenThrow(new ResourceNotFoundException("Expense claim not found: 99"));

        mockMvc.perform(get("/api/v1/expenses/99"))
                .andExpect(status().isNotFound());
    }
}
