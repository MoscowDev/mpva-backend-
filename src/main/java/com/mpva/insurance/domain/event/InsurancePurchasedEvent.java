package com.mpva.insurance.domain.event;

import com.mpva.shared.domain.DomainEvent;

import java.math.BigDecimal;

public class InsurancePurchasedEvent extends DomainEvent {
    private final String policyNumber;
    private final String propertyId;
    private final String ownerId;
    private final BigDecimal coverageAmount;

    public InsurancePurchasedEvent(String policyId, String policyNumber, String propertyId,
                                    String ownerId, BigDecimal coverageAmount) {
        super(policyId, "InsurancePolicy");
        this.policyNumber = policyNumber;
        this.propertyId = propertyId;
        this.ownerId = ownerId;
        this.coverageAmount = coverageAmount;
    }

    public String getPolicyNumber() { return policyNumber; }
    public String getPropertyId() { return propertyId; }
    public String getOwnerId() { return ownerId; }
    public BigDecimal getCoverageAmount() { return coverageAmount; }
}
