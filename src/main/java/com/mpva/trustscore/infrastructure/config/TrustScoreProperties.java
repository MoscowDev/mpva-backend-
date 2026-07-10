package com.mpva.trustscore.infrastructure.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Getter
@Setter
@Component
@ConfigurationProperties(prefix = "mpva.trust-score")
public class TrustScoreProperties {

    private Weights weights = new Weights();
    private RiskThresholds riskThresholds = new RiskThresholds();
    private int insuranceEligibilityMinimum = 50;

    @Getter
    @Setter
    public static class Weights {
        private int governmentRegistry = 30;
        private int legalReview = 25;
        private int siteSurvey = 20;
        private int documentCompleteness = 15;
        private int ownerHistory = 10;
    }

    @Getter
    @Setter
    public static class RiskThresholds {
        private int highRiskBelow = 40;
        private int mediumRiskBelow = 70;
        private int lowRiskBelow = 90;
    }
}
