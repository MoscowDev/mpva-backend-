package com.mpva.verification.domain.event;

import com.mpva.shared.domain.DomainEvent;

public class VerificationRequestedEvent extends DomainEvent {
    private final String propertyId;
    private final String buyerId;

    public VerificationRequestedEvent(String requestId, String propertyId, String buyerId) {
        super(requestId, "VerificationRequest");
        this.propertyId = propertyId;
        this.buyerId = buyerId;
    }

    public String getPropertyId() { return propertyId; }
    public String getBuyerId() { return buyerId; }
}
