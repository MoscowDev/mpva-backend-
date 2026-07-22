package com.mpva.insurance.api.controller;

import com.mpva.insurance.application.dto.InsuranceDtos;
import com.mpva.insurance.application.service.InsuranceService;
import com.mpva.shared.api.ApiResponse;
import com.mpva.shared.api.PagedResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Insurance", description = "Property insurance quotes, policies and coverage management")
@RestController
@RequestMapping("/api/v1/insurance/policies")
@SecurityRequirement(name = "Bearer Authentication")
public class InsuranceController {

    private final InsuranceService insuranceService;

    public InsuranceController(InsuranceService insuranceService) {
        this.insuranceService = insuranceService;
    }

    @Operation(summary = "Generate an insurance quote for a verified property")
    @PostMapping("/quotes")
    public ResponseEntity<ApiResponse<InsuranceDtos.InsurancePolicyResponse>> generateQuote(
            @Valid @RequestBody InsuranceDtos.GenerateQuoteRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.created(insuranceService.generateQuote(request)));
    }

    @Operation(summary = "Get insurance policy by ID")
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<InsuranceDtos.InsurancePolicyResponse>> getPolicy(@PathVariable String id) {
        return ResponseEntity.ok(ApiResponse.success(insuranceService.findById(id)));
    }

    @Operation(summary = "Get insurance policy by policy number")
    @GetMapping("/number/{policyNumber}")
    public ResponseEntity<ApiResponse<InsuranceDtos.InsurancePolicyResponse>> getByPolicyNumber(
            @PathVariable String policyNumber) {
        return ResponseEntity.ok(ApiResponse.success(insuranceService.findByPolicyNumber(policyNumber)));
    }

    @Operation(summary = "Get all policies for the current user")
    @GetMapping("/my")
    public ResponseEntity<ApiResponse<PagedResponse<InsuranceDtos.InsurancePolicyResponse>>> getMyPolicies(
            @AuthenticationPrincipal UserDetails principal,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(ApiResponse.success(
                insuranceService.findByOwner(principal.getUsername(),
                        PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt")))));
    }

    @Operation(summary = "Activate a policy after payment")
    @org.springframework.security.access.prepost.PreAuthorize("hasAuthority('PERMISSION_INSURANCE_PURCHASE')")
    @PostMapping("/{id}/activate")
    public ResponseEntity<ApiResponse<InsuranceDtos.InsurancePolicyResponse>> activatePolicy(
            @PathVariable String id,
            @Valid @RequestBody InsuranceDtos.ActivatePolicyRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Policy activated", insuranceService.activatePolicy(id, request)));
    }

    @Operation(summary = "Cancel an insurance policy")
    @PostMapping("/{id}/cancel")
    public ResponseEntity<ApiResponse<InsuranceDtos.InsurancePolicyResponse>> cancelPolicy(
            @PathVariable String id,
            @RequestParam String reason) {
        return ResponseEntity.ok(ApiResponse.success("Policy cancelled", insuranceService.cancelPolicy(id, reason)));
    }

    @Operation(summary = "Get risk classifications")
    @GetMapping("/risk-classifications")
    @org.springframework.security.access.prepost.PreAuthorize("permitAll()")
    public ResponseEntity<ApiResponse<java.util.List<String>>> getRiskClassifications() {
        return ResponseEntity.ok(ApiResponse.success(
                java.util.Arrays.stream(com.mpva.trustscore.domain.aggregate.RiskClassification.values())
                        .map(Enum::name)
                        .toList()
        ));
    }
}
