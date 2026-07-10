package com.mpva.insurance.application.dto;

import com.mpva.insurance.domain.aggregate.PolicyStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

public final class InsuranceDtos {

    private InsuranceDtos() {}

    public record GenerateQuoteRequest(
            @NotBlank String propertyId,
            @NotBlank String ownerId,
            String buyerId,
            @Positive BigDecimal propertyValue,
            int trustScore,
            String riskClassification
    ) {}

    public record ActivatePolicyRequest(
            @NotBlank String paymentReference
    ) {}

    public record InsurancePolicyResponse(
            String id,
            String policyNumber,
            String propertyId,
            String ownerId,
            String buyerId,
            PolicyStatus status,
            BigDecimal propertyValue,
            BigDecimal coverageAmount,
            BigDecimal annualPremium,
            int coveragePercentage,
            String riskClassification,
            int trustScore,
            LocalDate startDate,
            LocalDate expiryDate,
            Instant quoteValidUntil,
            String paymentReference,
            Instant createdAt
    ) {}
}
