package com.mpva.verification.domain.event;

import com.mpva.shared.domain.DomainEvent;

public class VerificationSubmittedEvent extends DomainEvent {
    private final String reference;
    private final String propertyId;
    private final String ownerId;

    public VerificationSubmittedEvent(String verificationId, String reference, String propertyId, String ownerId) {
        super(verificationId, "VerificationRequest");
        this.reference = reference;
        this.propertyId = propertyId;
        this.ownerId = ownerId;
    }

    public String getReference() { return reference; }
    public String getPropertyId() { return propertyId; }
    public String getOwnerId() { return ownerId; }
}
