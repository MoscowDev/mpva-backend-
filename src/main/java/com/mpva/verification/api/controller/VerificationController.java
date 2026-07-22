package com.mpva.verification.api.controller;

import com.mpva.shared.api.ApiResponse;
import com.mpva.shared.api.PagedResponse;
import com.mpva.verification.application.dto.VerificationDtos;
import com.mpva.verification.application.service.VerificationService;
import com.mpva.verification.domain.aggregate.RequestStatus;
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
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Verification", description = "Property verification workflow management")
@RestController
@RequestMapping("/api/v1/verifications")
@SecurityRequirement(name = "Bearer Authentication")
public class VerificationController {

    private final VerificationService verificationService;

    public VerificationController(VerificationService verificationService) {
        this.verificationService = verificationService;
    }

    @Operation(summary = "Submit a property for verification")
    @PreAuthorize("hasAuthority('PERMISSION_VERIFICATION_REQUEST')")
    @PostMapping
    public ResponseEntity<ApiResponse<VerificationDtos.VerificationResponse>> createVerification(
            @Valid @RequestBody VerificationDtos.CreateVerificationRequest request,
            @AuthenticationPrincipal UserDetails principal) {
        VerificationDtos.VerificationResponse vr = verificationService.createVerification(principal.getUsername(), request);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.created(vr));
    }

    @Operation(summary = "Get verification by reference number")
    @GetMapping("/reference/{reference}")
    public ResponseEntity<ApiResponse<VerificationDtos.VerificationResponse>> getByReference(@PathVariable String reference) {
        return ResponseEntity.ok(ApiResponse.success(verificationService.findByReference(reference)));
    }

    @Operation(summary = "Get verification for a specific property")
    @GetMapping("/property/{propertyId}")
    public ResponseEntity<ApiResponse<VerificationDtos.VerificationResponse>> getByProperty(@PathVariable String propertyId) {
        return ResponseEntity.ok(ApiResponse.success(verificationService.findByPropertyId(propertyId)));
    }

    @Operation(summary = "List verifications by status (officer/admin)")
    @PreAuthorize("hasAuthority('PERMISSION_VERIFICATION_REVIEW')")
    @GetMapping
    public ResponseEntity<ApiResponse<PagedResponse<VerificationDtos.VerificationResponse>>> listByStatus(
            @RequestParam(defaultValue = "PENDING") RequestStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(ApiResponse.success(
            verificationService.findByStatus(status,
                PageRequest.of(page, size, Sort.by(Sort.Direction.ASC, "dueDate")))));
    }

    @Operation(summary = "Get all verifications requested by current user")
    @GetMapping("/my")
    public ResponseEntity<ApiResponse<PagedResponse<VerificationDtos.VerificationResponse>>> getMyVerifications(
            @AuthenticationPrincipal UserDetails principal,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(ApiResponse.success(
            verificationService.findByOwner(principal.getUsername(),
                PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt")))));
    }

    @Operation(summary = "Assign verification to an officer")
    @PreAuthorize("hasAuthority('PERMISSION_VERIFICATION_ASSIGN')")
    @PostMapping("/{id}/assign")
    public ResponseEntity<ApiResponse<VerificationDtos.VerificationResponse>> assign(
            @PathVariable String id,
            @Valid @RequestBody VerificationDtos.AssignOfficerRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Verification assigned", verificationService.assignOfficer(id, request)));
    }

    @Operation(summary = "Mark survey step as completed")
    @PreAuthorize("hasAuthority('PERMISSION_SURVEY_CONDUCT')")
    @PostMapping("/{id}/survey/complete")
    public ResponseEntity<ApiResponse<VerificationDtos.VerificationResponse>> completeSurvey(
            @PathVariable String id,
            @Valid @RequestBody VerificationDtos.StepCompletionRequest request,
            @AuthenticationPrincipal UserDetails principal) {
        return ResponseEntity.ok(ApiResponse.success("Survey completed",
                verificationService.markSurveyCompleted(id, principal.getUsername(), request)));
    }

    @Operation(summary = "Mark legal review step as completed")
    @PreAuthorize("hasAuthority('PERMISSION_LEGAL_REVIEW')")
    @PostMapping("/{id}/legal/complete")
    public ResponseEntity<ApiResponse<VerificationDtos.VerificationResponse>> completeLegal(
            @PathVariable String id,
            @Valid @RequestBody VerificationDtos.StepCompletionRequest request,
            @AuthenticationPrincipal UserDetails principal) {
        return ResponseEntity.ok(ApiResponse.success("Legal review completed",
                verificationService.markLegalReviewCompleted(id, principal.getUsername(), request)));
    }

    @Operation(summary = "Mark registry check step as completed")
    @PreAuthorize("hasAuthority('PERMISSION_REGISTRY_CHECK')")
    @PostMapping("/{id}/registry/complete")
    public ResponseEntity<ApiResponse<VerificationDtos.VerificationResponse>> completeRegistry(
            @PathVariable String id,
            @Valid @RequestBody VerificationDtos.StepCompletionRequest request,
            @AuthenticationPrincipal UserDetails principal) {
        return ResponseEntity.ok(ApiResponse.success("Registry check completed",
                verificationService.markRegistryCheckCompleted(id, principal.getUsername(), request)));
    }

    @Operation(summary = "Complete verification (approve)")
    @PreAuthorize("hasAuthority('PERMISSION_VERIFICATION_APPROVE')")
    @PostMapping("/{id}/complete")
    public ResponseEntity<ApiResponse<VerificationDtos.VerificationResponse>> completeVerification(
            @PathVariable String id,
            @Valid @RequestBody VerificationDtos.OutcomeRequest request,
            @AuthenticationPrincipal UserDetails principal) {
        return ResponseEntity.ok(ApiResponse.success("Verification completed",
                verificationService.completeVerification(id, principal.getUsername(), request)));
    }

    @Operation(summary = "Fail a verification")
    @PreAuthorize("hasAuthority('PERMISSION_VERIFICATION_REJECT')")
    @PostMapping("/{id}/fail")
    public ResponseEntity<ApiResponse<VerificationDtos.VerificationResponse>> failVerification(
            @PathVariable String id,
            @Valid @RequestBody VerificationDtos.OutcomeRequest request,
            @AuthenticationPrincipal UserDetails principal) {
        return ResponseEntity.ok(ApiResponse.success("Verification failed",
                verificationService.failVerification(id, principal.getUsername(), request)));
    }

    @Operation(summary = "Escalate a verification")
    @PreAuthorize("hasAuthority('PERMISSION_VERIFICATION_ESCALATE')")
    @PostMapping("/{id}/escalate")
    public ResponseEntity<ApiResponse<VerificationDtos.VerificationResponse>> escalate(
            @PathVariable String id,
            @Valid @RequestBody VerificationDtos.EscalationRequest request,
            @AuthenticationPrincipal UserDetails principal) {
        return ResponseEntity.ok(ApiResponse.success("Verification escalated",
                verificationService.escalate(id, principal.getUsername(), request)));
    }

    @Operation(summary = "Get verification priorities")
    @GetMapping("/priorities")
    @PreAuthorize("permitAll()")
    public ResponseEntity<ApiResponse<java.util.List<String>>> getPriorities() {
        return ResponseEntity.ok(ApiResponse.success(
                java.util.Arrays.stream(com.mpva.verification.domain.aggregate.VerificationPriority.values())
                        .map(Enum::name)
                        .toList()
        ));
    }

    @Operation(summary = "Get verification statuses")
    @GetMapping("/statuses")
    @PreAuthorize("permitAll()")
    public ResponseEntity<ApiResponse<java.util.List<String>>> getStatuses() {
        return ResponseEntity.ok(ApiResponse.success(
                java.util.Arrays.stream(com.mpva.verification.domain.aggregate.RequestStatus.values())
                        .map(Enum::name)
                        .toList()
        ));
    }
}
