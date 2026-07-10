package com.mpva.claims.domain.event;

import com.mpva.shared.domain.DomainEvent;
import java.math.BigDecimal;

public class ClaimSubmittedEvent extends DomainEvent {
    private final String claimNumber; private final String policyId;
    private final String ownerId; private final BigDecimal claimAmount;

    public ClaimSubmittedEvent(String claimId, String claimNumber, String policyId, String ownerId, BigDecimal claimAmount) {
        super(claimId, "InsuranceClaim");
        this.claimNumber = claimNumber; this.policyId = policyId;
        this.ownerId = ownerId; this.claimAmount = claimAmount;
    }
    public String getClaimNumber() { return claimNumber; }
    public String getPolicyId() { return policyId; }
    public String getOwnerId() { return ownerId; }
    public BigDecimal getClaimAmount() { return claimAmount; }
}
