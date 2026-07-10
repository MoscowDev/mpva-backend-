package com.mpva.trustscore.domain.aggregate;

import com.mpva.shared.domain.AggregateRoot;
import com.mpva.trustscore.domain.event.TrustScoreCalculatedEvent;
import jakarta.persistence.*;
import lombok.Getter;

import java.time.Instant;

@Getter
@Entity
@Table(name = "trust_scores", indexes = {
        @Index(name = "idx_ts_property_id", columnList = "property_id", unique = true),
        @Index(name = "idx_ts_verification_id", columnList = "verification_id"),
        @Index(name = "idx_ts_score", columnList = "score"),
        @Index(name = "idx_ts_risk", columnList = "risk_classification")
})
public class TrustScore extends AggregateRoot {

    @Column(name = "property_id", nullable = false, length = 36, unique = true)
    private String propertyId;

    @Column(name = "verification_id", nullable = false, length = 36)
    private String verificationId;

    @Column(name = "owner_id", nullable = false, length = 36)
    private String ownerId;

    @Column(name = "score", nullable = false)
    private int score;

    @Enumerated(EnumType.STRING)
    @Column(name = "risk_classification", nullable = false, length = 20)
    private RiskClassification riskClassification;

    @Column(name = "registry_score", nullable = false)
    private int registryScore;

    @Column(name = "legal_score", nullable = false)
    private int legalScore;

    @Column(name = "survey_score", nullable = false)
    private int surveyScore;

    @Column(name = "document_score", nullable = false)
    private int documentScore;

    @Column(name = "history_score", nullable = false)
    private int historyScore;

    @Column(name = "insurance_eligible", nullable = false)
    private boolean insuranceEligible;

    @Column(name = "calculated_at", nullable = false)
    private Instant calculatedAt;

    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes;

    protected TrustScore() {}

    public static TrustScore calculate(String propertyId, String verificationId, String ownerId,
                                        ScoreBreakdown breakdown, RiskClassification risk,
                                        boolean insuranceEligible) {
        TrustScore ts = new TrustScore();
        ts.propertyId = propertyId;
        ts.verificationId = verificationId;
        ts.ownerId = ownerId;
        ts.score = breakdown.total();
        ts.registryScore = breakdown.registryScore();
        ts.legalScore = breakdown.legalScore();
        ts.surveyScore = breakdown.surveyScore();
        ts.documentScore = breakdown.documentScore();
        ts.historyScore = breakdown.historyScore();
        ts.riskClassification = risk;
        ts.insuranceEligible = insuranceEligible;
        ts.calculatedAt = Instant.now();

        ts.registerEvent(new TrustScoreCalculatedEvent(
                ts.getId(), propertyId, ownerId, breakdown.total(), risk, insuranceEligible));
        return ts;
    }

    public void recalculate(ScoreBreakdown breakdown, RiskClassification risk, boolean insuranceEligible) {
        this.score = breakdown.total();
        this.registryScore = breakdown.registryScore();
        this.legalScore = breakdown.legalScore();
        this.surveyScore = breakdown.surveyScore();
        this.documentScore = breakdown.documentScore();
        this.historyScore = breakdown.historyScore();
        this.riskClassification = risk;
        this.insuranceEligible = insuranceEligible;
        this.calculatedAt = Instant.now();

        registerEvent(new TrustScoreCalculatedEvent(
                getId(), propertyId, ownerId, this.score, risk, insuranceEligible));
    }

    public record ScoreBreakdown(
            int registryScore,
            int legalScore,
            int surveyScore,
            int documentScore,
            int historyScore
    ) {
        public int total() {
            return registryScore + legalScore + surveyScore + documentScore + historyScore;
        }
    }
}
