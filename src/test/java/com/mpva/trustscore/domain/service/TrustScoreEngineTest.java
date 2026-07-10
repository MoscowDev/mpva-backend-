package com.mpva.trustscore.domain.service;

import com.mpva.trustscore.domain.aggregate.RiskClassification;
import com.mpva.trustscore.domain.aggregate.TrustScore.ScoreBreakdown;
import com.mpva.trustscore.infrastructure.config.TrustScoreProperties;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TrustScoreEngineTest {

    private TrustScoreEngine trustScoreEngine;
    private TrustScoreProperties properties;

    @BeforeEach
    void setUp() {
        properties = new TrustScoreProperties();
        
        // Setup standard weights
        properties.getWeights().setGovernmentRegistry(30);
        properties.getWeights().setLegalReview(25);
        properties.getWeights().setSiteSurvey(20);
        properties.getWeights().setDocumentCompleteness(15);
        properties.getWeights().setOwnerHistory(10);

        // Setup thresholds
        properties.getRiskThresholds().setHighRiskBelow(40);
        properties.getRiskThresholds().setMediumRiskBelow(70);
        properties.getRiskThresholds().setLowRiskBelow(90);
        properties.setInsuranceEligibilityMinimum(50);

        trustScoreEngine = new TrustScoreEngine(properties);
    }

    @Test
    void testPerfectScore() {
        ScoreBreakdown breakdown = trustScoreEngine.calculate(
                true, // registryPassed
                true, // ownerMatches
                true, // legalApproved
                true, // noEncumbrance
                true, // noDispute
                true, // boundaryVerified
                true, // surveyPassed
                5,    // documentCount (max 5)
                true  // hasPriorHistory
        );

        assertEquals(100, breakdown.total());
        assertEquals(30, breakdown.registryScore());
        assertEquals(25, breakdown.legalScore());
        assertEquals(20, breakdown.surveyScore());
        assertEquals(15, breakdown.documentScore());
        assertEquals(10, breakdown.historyScore());

        RiskClassification risk = trustScoreEngine.classify(breakdown.total());
        assertEquals(RiskClassification.VERY_LOW_RISK, risk);

        assertTrue(trustScoreEngine.isInsuranceEligible(breakdown.total()));
    }

    @Test
    void testPartialFailureScore() {
        ScoreBreakdown breakdown = trustScoreEngine.calculate(
                true,  // registryPassed (60)
                false, // ownerMatches (0) -> raw registry = 60/100, weighted 30% = 18
                true,  // legalApproved
                false, // hasEncumbrance -> raw = 50 + 20 = 70/100, weighted 25% = 18
                true,  // noDispute
                false, // boundaryVerified -> raw = 60/100, weighted 20% = 12
                true,  // surveyPassed
                2,     // 2 docs -> 40/100, weighted 15% = 6
                false  // no history -> 0
        );

        // 18 + 18 + 12 + 6 + 0 = 54
        assertEquals(54, breakdown.total());
        
        RiskClassification risk = trustScoreEngine.classify(breakdown.total());
        assertEquals(RiskClassification.MEDIUM_RISK, risk); // 54 is >= 40 and < 70

        assertTrue(trustScoreEngine.isInsuranceEligible(breakdown.total())); // 54 >= 50
    }

    @Test
    void testHighRiskFailureScore() {
        ScoreBreakdown breakdown = trustScoreEngine.calculate(
                false, false,
                false, false, false,
                false, false,
                0, false
        );

        assertEquals(0, breakdown.total());
        
        RiskClassification risk = trustScoreEngine.classify(breakdown.total());
        assertEquals(RiskClassification.HIGH_RISK, risk); // 0 < 40

        assertFalse(trustScoreEngine.isInsuranceEligible(breakdown.total()));
    }
}
