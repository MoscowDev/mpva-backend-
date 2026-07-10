package com.mpva.claims.domain.event;

import com.mpva.shared.domain.DomainEvent;
import java.math.BigDecimal;

public class ClaimApprovedEvent extends DomainEvent {
    private final String claimNumber; private final String policyId;
    private final String ownerId; private final BigDecimal approvedAmount;

    public ClaimApprovedEvent(String claimId, String claimNumber, String policyId, String ownerId, BigDecimal approvedAmount) {
        super(claimId, "InsuranceClaim");
        this.claimNumber = claimNumber; this.policyId = policyId;
        this.ownerId = ownerId; this.approvedAmount = approvedAmount;
    }
    public String getClaimNumber() { return claimNumber; }
    public String getPolicyId() { return policyId; }
    public String getOwnerId() { return ownerId; }
    public BigDecimal getApprovedAmount() { return approvedAmount; }
}
