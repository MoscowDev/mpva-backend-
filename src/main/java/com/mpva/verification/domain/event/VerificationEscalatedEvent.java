package com.mpva.verification.domain.event;

import com.mpva.shared.domain.DomainEvent;

public class VerificationEscalatedEvent extends DomainEvent {
    private final String reference;
    private final String propertyId;
    private final String ownerId;
    private final String reason;

    public VerificationEscalatedEvent(String verificationId, String reference, String propertyId,
                                       String ownerId, String reason) {
        super(verificationId, "VerificationRequest");
        this.reference = reference;
        this.propertyId = propertyId;
        this.ownerId = ownerId;
        this.reason = reason;
    }

    public String getReference() { return reference; }
    public String getPropertyId() { return propertyId; }
    public String getOwnerId() { return ownerId; }
    public String getReason() { return reason; }
}
