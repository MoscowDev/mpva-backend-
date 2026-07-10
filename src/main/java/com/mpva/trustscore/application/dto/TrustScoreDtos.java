package com.mpva.trustscore.application.dto;

import com.mpva.trustscore.domain.aggregate.RiskClassification;
import jakarta.validation.constraints.NotBlank;

import java.time.Instant;

public final class TrustScoreDtos {

    private TrustScoreDtos() {}

    public record CalculateTrustScoreRequest(
            @NotBlank String propertyId,
            @NotBlank String verificationId,
            @NotBlank String ownerId,
            boolean registryPassed,
            boolean ownerMatches,
            boolean legalApproved,
            boolean noEncumbrance,
            boolean noDispute,
            boolean boundaryVerified,
            boolean surveyPassed,
            int documentCount,
            boolean hasPriorHistory
    ) {}

    public record TrustScoreResponse(
            String id,
            String propertyId,
            String verificationId,
            String ownerId,
            int score,
            RiskClassification riskClassification,
            int registryScore,
            int legalScore,
            int surveyScore,
            int documentScore,
            int historyScore,
            boolean insuranceEligible,
            Instant calculatedAt
    ) {}
}
