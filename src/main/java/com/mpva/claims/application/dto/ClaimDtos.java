package com.mpva.claims.application.dto;

import com.mpva.claims.domain.aggregate.ClaimStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

public final class ClaimDtos {

    private ClaimDtos() {}

    public record SubmitClaimRequest(
            @NotBlank String policyId,
            @NotBlank String propertyId,
            @NotBlank String ownerId,
            @NotNull @Positive BigDecimal claimAmount,
            @NotBlank String claimDescription,
            @NotNull LocalDate incidentDate
    ) {}

    public record ReviewDecisionRequest(
            @NotBlank String reviewerId,
            BigDecimal approvedAmount,
            @NotBlank String notes
    ) {}

    public record RejectionRequest(
            @NotBlank String reviewerId,
            @NotBlank String reason
    ) {}

    public record SettlementRequest(
            @NotBlank String settlementReference
    ) {}

    public record ClaimResponse(
            String id,
            String claimNumber,
            String policyId,
            String propertyId,
            String ownerId,
            ClaimStatus status,
            BigDecimal claimAmount,
            BigDecimal approvedAmount,
            String claimDescription,
            LocalDate incidentDate,
            String reviewerId,
            String reviewNotes,
            String rejectionReason,
            String settlementReference,
            Instant resolvedAt,
            Instant createdAt
    ) {}
}
