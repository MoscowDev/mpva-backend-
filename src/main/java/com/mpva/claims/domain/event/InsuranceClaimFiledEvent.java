package com.mpva.claims.domain.event;

import com.mpva.shared.domain.DomainEvent;

public class InsuranceClaimFiledEvent extends DomainEvent {
    private final String policyId;
    private final String description;

    public InsuranceClaimFiledEvent(String claimId, String policyId, String description) {
        super(claimId, "InsuranceClaim");
        this.policyId = policyId;
        this.description = description;
    }

    public String getPolicyId() { return policyId; }
    public String getDescription() { return description; }
}
