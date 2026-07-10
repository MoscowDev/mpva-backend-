package com.mpva.claims.domain.event;

import com.mpva.shared.domain.DomainEvent;

public class ClaimRejectedEvent extends DomainEvent {
    private final String claimNumber; private final String policyId;
    private final String ownerId; private final String reason;

    public ClaimRejectedEvent(String claimId, String claimNumber, String policyId, String ownerId, String reason) {
        super(claimId, "InsuranceClaim");
        this.claimNumber = claimNumber; this.policyId = policyId;
        this.ownerId = ownerId; this.reason = reason;
    }
    public String getClaimNumber() { return claimNumber; }
    public String getPolicyId() { return policyId; }
    public String getOwnerId() { return ownerId; }
    public String getReason() { return reason; }
}
