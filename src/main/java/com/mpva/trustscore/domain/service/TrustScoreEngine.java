package com.mpva.trustscore.domain.service;

import com.mpva.trustscore.domain.aggregate.RiskClassification;
import com.mpva.trustscore.domain.aggregate.TrustScore.ScoreBreakdown;
import com.mpva.trustscore.infrastructure.config.TrustScoreProperties;
import org.springframework.stereotype.Component;

/**
 * The weighted scoring engine. Each component contributes a proportional
 * sub-score based on configurable weights. All inputs are normalised to 0-100
 * before weighting so the final score is also 0-100.
 */
@Component
public class TrustScoreEngine {

    private final TrustScoreProperties properties;

    public TrustScoreEngine(TrustScoreProperties properties) {
        this.properties = properties;
    }

    /**
     * @param registryPassed    government registry verified with no issues
     * @param ownerMatches      registered owner matches claimant
     * @param legalApproved     legal review approved with no encumbrances/disputes
     * @param noEncumbrance     no encumbrances found
     * @param noDispute         no court disputes
     * @param boundaryVerified  GPS boundary matches survey plan
     * @param surveyPassed      survey inspection passed
     * @param documentCount     number of uploaded ownership documents (max counts at 5+)
     * @param hasPriorHistory   owner has prior verified property history
     */
    public ScoreBreakdown calculate(boolean registryPassed, boolean ownerMatches,
                                     boolean legalApproved, boolean noEncumbrance, boolean noDispute,
                                     boolean boundaryVerified, boolean surveyPassed,
                                     int documentCount, boolean hasPriorHistory) {

        var w = properties.getWeights();

        // Registry component: 0-100 internal, weighted
        int registryRaw = 0;
        if (registryPassed) registryRaw += 60;
        if (ownerMatches) registryRaw += 40;
        int registryScore = weighted(registryRaw, w.getGovernmentRegistry());

        // Legal component
        int legalRaw = 0;
        if (legalApproved) legalRaw += 50;
        if (noEncumbrance) legalRaw += 30;
        if (noDispute) legalRaw += 20;
        int legalScore = weighted(legalRaw, w.getLegalReview());

        // Survey component
        int surveyRaw = 0;
        if (surveyPassed) surveyRaw += 60;
        if (boundaryVerified) surveyRaw += 40;
        int surveyScore = weighted(surveyRaw, w.getSiteSurvey());

        // Document completeness component
        int docRaw = Math.min(documentCount, 5) * 20; // max 5 docs = 100
        int documentScore = weighted(docRaw, w.getDocumentCompleteness());

        // Owner history component
        int historyRaw = hasPriorHistory ? 100 : 0;
        int historyScore = weighted(historyRaw, w.getOwnerHistory());

        return new ScoreBreakdown(registryScore, legalScore, surveyScore, documentScore, historyScore);
    }

    public RiskClassification classify(int score) {
        var t = properties.getRiskThresholds();
        if (score < t.getHighRiskBelow()) return RiskClassification.HIGH_RISK;
        if (score < t.getMediumRiskBelow()) return RiskClassification.MEDIUM_RISK;
        if (score < t.getLowRiskBelow()) return RiskClassification.LOW_RISK;
        return RiskClassification.VERY_LOW_RISK;
    }

    public boolean isInsuranceEligible(int score) {
        return score >= properties.getInsuranceEligibilityMinimum();
    }

    private int weighted(int rawScore, int weightPercent) {
        return (int) Math.round(rawScore * weightPercent / 100.0);
    }
}
