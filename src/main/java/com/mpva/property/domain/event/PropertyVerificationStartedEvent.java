package com.mpva.property.domain.event;

import com.mpva.shared.domain.DomainEvent;

public class PropertyVerificationStartedEvent extends DomainEvent {
    private final String verificationReference;

    public PropertyVerificationStartedEvent(String propertyId, String verificationReference) {
        super(propertyId, "Property");
        this.verificationReference = verificationReference;
    }

    public String getVerificationReference() { return verificationReference; }
}
