package com.mpva.registry.domain.event;

import com.mpva.registry.domain.aggregate.RegistryCheckStatus;
import com.mpva.shared.domain.DomainEvent;

public class RegistryCheckCompletedEvent extends DomainEvent {
    private final String verificationId;
    private final String propertyId;
    private final RegistryCheckStatus outcome;

    public RegistryCheckCompletedEvent(String checkId, String verificationId,
                                        String propertyId, RegistryCheckStatus outcome) {
        super(checkId, "RegistryCheck");
        this.verificationId = verificationId;
        this.propertyId = propertyId;
        this.outcome = outcome;
    }

    public String getVerificationId() { return verificationId; }
    public String getPropertyId() { return propertyId; }
    public RegistryCheckStatus getOutcome() { return outcome; }
}
