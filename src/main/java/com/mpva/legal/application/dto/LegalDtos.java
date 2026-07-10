package com.mpva.legal.application.dto;

import com.mpva.legal.domain.aggregate.LegalReviewStatus;
import jakarta.validation.constraints.NotBlank;

import java.time.Instant;

public final class LegalDtos {

    private LegalDtos() {}

    public record CreateLegalReviewRequest(
            @NotBlank String propertyId,
            @NotBlank String verificationId
    ) {}

    public record AssignReviewerRequest(
            @NotBlank String reviewerId
    ) {}

    public record ApprovalRequest(
            boolean ownershipValid,
            boolean hasEncumbrance,
            String encumbranceDetails,
            boolean hasCourtDispute,
            String courtDisputeDetails,
            @NotBlank String legalRemarks
    ) {}

    public record RejectionRequest(
            @NotBlank String reason
    ) {}

    public record LegalReviewResponse(
            String id,
            String propertyId,
            String verificationId,
            String reviewerId,
            LegalReviewStatus status,
            Boolean ownershipValid,
            boolean hasEncumbrance,
            String encumbranceDetails,
            boolean hasCourtDispute,
            String courtDisputeDetails,
            String legalRemarks,
            String rejectionReason,
            Instant completedAt,
            Instant createdAt
    ) {}
}
