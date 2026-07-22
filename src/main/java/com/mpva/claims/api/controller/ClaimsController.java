package com.mpva.claims.api.controller;

import com.mpva.claims.application.dto.ClaimDtos;
import com.mpva.claims.application.service.ClaimsService;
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

@Tag(name = "Claims", description = "Insurance claims submission and review workflow")
@RestController
@RequestMapping("/api/v1/insurance/claims")
@SecurityRequirement(name = "Bearer Authentication")
public class ClaimsController {

    private final ClaimsService claimsService;

    public ClaimsController(ClaimsService claimsService) {
        this.claimsService = claimsService;
    }

    @Operation(summary = "Submit an insurance claim")
    @PostMapping
    public ResponseEntity<ApiResponse<ClaimDtos.ClaimResponse>> submitClaim(
            @Valid @RequestBody ClaimDtos.SubmitClaimRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.created(claimsService.submitClaim(request)));
    }

    @Operation(summary = "Get claim by ID")
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ClaimDtos.ClaimResponse>> getClaim(@PathVariable String id) {
        return ResponseEntity.ok(ApiResponse.success(claimsService.findById(id)));
    }

    @Operation(summary = "Get all claims for the current user")
    @GetMapping("/my")
    public ResponseEntity<ApiResponse<PagedResponse<ClaimDtos.ClaimResponse>>> getMyClaims(
            @AuthenticationPrincipal UserDetails principal,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(ApiResponse.success(
                claimsService.findByOwner(principal.getUsername(),
                        PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt")))));
    }

    @Operation(summary = "Start claim review")
    @PostMapping("/{id}/review")
    public ResponseEntity<ApiResponse<ClaimDtos.ClaimResponse>> startReview(
            @PathVariable String id, @RequestParam String reviewerId) {
        return ResponseEntity.ok(ApiResponse.success("Review started", claimsService.startReview(id, reviewerId)));
    }

    @Operation(summary = "Approve a claim")
    @PostMapping("/{id}/approve")
    public ResponseEntity<ApiResponse<ClaimDtos.ClaimResponse>> approveClaim(
            @PathVariable String id, @Valid @RequestBody ClaimDtos.ReviewDecisionRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Claim approved", claimsService.approve(id, request)));
    }

    @Operation(summary = "Reject a claim")
    @PostMapping("/{id}/reject")
    public ResponseEntity<ApiResponse<ClaimDtos.ClaimResponse>> rejectClaim(
            @PathVariable String id, @Valid @RequestBody ClaimDtos.RejectionRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Claim rejected", claimsService.reject(id, request)));
    }

    @Operation(summary = "Settle an approved claim")
    @PostMapping("/{id}/settle")
    public ResponseEntity<ApiResponse<ClaimDtos.ClaimResponse>> settleClaim(
            @PathVariable String id, @Valid @RequestBody ClaimDtos.SettlementRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Claim settled", claimsService.settle(id, request)));
    }
    @Operation(summary = "Get claim statuses")
    @GetMapping("/statuses")
    @org.springframework.security.access.prepost.PreAuthorize("permitAll()")
    public ResponseEntity<ApiResponse<java.util.List<String>>> getClaimStatuses() {
        return ResponseEntity.ok(ApiResponse.success(
                java.util.Arrays.stream(com.mpva.claims.domain.aggregate.ClaimStatus.values())
                        .map(Enum::name)
                        .toList()
        ));
    }
}
