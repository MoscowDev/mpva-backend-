package com.mpva.trustscore.domain.event;

import com.mpva.shared.domain.DomainEvent;
import com.mpva.trustscore.domain.aggregate.RiskClassification;

public class TrustScoreCalculatedEvent extends DomainEvent {
    private final String propertyId;
    private final String ownerId;
    private final int score;
    private final RiskClassification riskClassification;
    private final boolean insuranceEligible;

    public TrustScoreCalculatedEvent(String trustScoreId, String propertyId, String ownerId,
                                      int score, RiskClassification riskClassification, boolean insuranceEligible) {
        super(trustScoreId, "TrustScore");
        this.propertyId = propertyId;
        this.ownerId = ownerId;
        this.score = score;
        this.riskClassification = riskClassification;
        this.insuranceEligible = insuranceEligible;
    }

    public String getPropertyId() { return propertyId; }
    public String getOwnerId() { return ownerId; }
    public int getScore() { return score; }
    public RiskClassification getRiskClassification() { return riskClassification; }
    public boolean isInsuranceEligible() { return insuranceEligible; }
}
