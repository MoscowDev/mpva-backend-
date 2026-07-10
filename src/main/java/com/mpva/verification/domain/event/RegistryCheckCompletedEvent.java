package com.mpva.verification.domain.event;

import com.mpva.shared.domain.DomainEvent;

public class RegistryCheckCompletedEvent extends DomainEvent {
    private final String reference;
    private final String propertyId;

    public RegistryCheckCompletedEvent(String verificationId, String reference, String propertyId) {
        super(verificationId, "VerificationRequest");
        this.reference = reference;
        this.propertyId = propertyId;
    }

    public String getReference() { return reference; }
    public String getPropertyId() { return propertyId; }
}
