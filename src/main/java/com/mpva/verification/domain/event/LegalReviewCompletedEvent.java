package com.mpva.verification.domain.event;

import com.mpva.shared.domain.DomainEvent;

public class LegalReviewCompletedEvent extends DomainEvent {
    private final String reference;
    private final String propertyId;

    public LegalReviewCompletedEvent(String verificationId, String reference, String propertyId) {
        super(verificationId, "VerificationRequest");
        this.reference = reference;
        this.propertyId = propertyId;
    }

    public String getReference() { return reference; }
    public String getPropertyId() { return propertyId; }
}
