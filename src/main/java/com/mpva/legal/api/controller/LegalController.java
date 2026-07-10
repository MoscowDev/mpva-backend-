package com.mpva.legal.api.controller;

import com.mpva.legal.application.dto.LegalDtos;
import com.mpva.legal.application.service.LegalService;
import com.mpva.shared.api.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Legal Reviews", description = "Property ownership legal review and validation")
@RestController
@RequestMapping("/api/v1/legal-reviews")
@SecurityRequirement(name = "Bearer Authentication")
public class LegalController {

    private final LegalService legalService;

    public LegalController(LegalService legalService) {
        this.legalService = legalService;
    }

    @Operation(summary = "Create a legal review for a property")
    @PostMapping
    public ResponseEntity<ApiResponse<LegalDtos.LegalReviewResponse>> createReview(
            @Valid @RequestBody LegalDtos.CreateLegalReviewRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.created(legalService.createReview(request)));
    }

    @Operation(summary = "Get legal review by verification ID")
    @GetMapping("/verification/{verificationId}")
    public ResponseEntity<ApiResponse<LegalDtos.LegalReviewResponse>> getByVerification(
            @PathVariable String verificationId) {
        return ResponseEntity.ok(ApiResponse.success(legalService.findByVerificationId(verificationId)));
    }

    @Operation(summary = "Assign a legal reviewer")
    @PostMapping("/{id}/assign")
    public ResponseEntity<ApiResponse<LegalDtos.LegalReviewResponse>> assignReviewer(
            @PathVariable String id,
            @Valid @RequestBody LegalDtos.AssignReviewerRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Reviewer assigned", legalService.assignReviewer(id, request)));
    }

    @Operation(summary = "Approve a legal review")
    @PostMapping("/{id}/approve")
    public ResponseEntity<ApiResponse<LegalDtos.LegalReviewResponse>> approve(
            @PathVariable String id,
            @Valid @RequestBody LegalDtos.ApprovalRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Legal review approved", legalService.approve(id, request)));
    }

    @Operation(summary = "Reject a legal review")
    @PostMapping("/{id}/reject")
    public ResponseEntity<ApiResponse<LegalDtos.LegalReviewResponse>> reject(
            @PathVariable String id,
            @Valid @RequestBody LegalDtos.RejectionRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Legal review rejected", legalService.reject(id, request)));
    }
}
