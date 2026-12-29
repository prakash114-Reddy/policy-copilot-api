package com.prakash.policycopilot;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/expenses")
public class ExpenseClaimController {

    private final ExpenseClaimService service;

    public ExpenseClaimController(ExpenseClaimService service) {
        this.service = service;
    }

    public record CreateExpenseRequest(
            @NotBlank @Email String employeeEmail,
            @NotNull @DecimalMin(value = "0.01", message = "Amount must be greater than zero") BigDecimal amount,
            @NotBlank String category,
            String description
    ) {
    }

    public record UpdateStatusRequest(
            @NotBlank String status
    ) {
    }

    @PostMapping
    public ResponseEntity<ExpenseClaim> create(@Valid @RequestBody CreateExpenseRequest request) {
        ExpenseClaim saved = service.createClaim(request);
        return ResponseEntity.created(URI.create("/api/v1/expenses/" + saved.getId())).body(saved);
    }

    @GetMapping
    public List<ExpenseClaim> list() {
        return service.listClaims();
    }

    @GetMapping("/{id}")
    public ExpenseClaim getById(@PathVariable("id") Long id) {
        return service.getClaim(id);
    }

    @PatchMapping("/{id}/status")
    public ExpenseClaim updateStatus(
            @PathVariable("id") Long id,
            @Valid @RequestBody UpdateStatusRequest request
    ) {
        return service.updateStatus(id, request.status());
    }
}
