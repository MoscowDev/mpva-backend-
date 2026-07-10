package com.mpva.verification.domain.event;

import com.mpva.shared.domain.DomainEvent;

public class VerificationAssignedEvent extends DomainEvent {
    private final String reference;
    private final String propertyId;
    private final String officerId;

    public VerificationAssignedEvent(String verificationId, String reference, String propertyId, String officerId) {
        super(verificationId, "VerificationRequest");
        this.reference = reference;
        this.propertyId = propertyId;
        this.officerId = officerId;
    }

    public String getReference() { return reference; }
    public String getPropertyId() { return propertyId; }
    public String getOfficerId() { return officerId; }
}
