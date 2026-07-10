package com.mpva.property.domain.event;

import com.mpva.shared.domain.DomainEvent;

public class PropertyVerifiedEvent extends DomainEvent {
    private final String ownerId;
    private final int trustScore;

    public PropertyVerifiedEvent(String propertyId, String ownerId, int trustScore) {
        super(propertyId, "Property");
        this.ownerId = ownerId;
        this.trustScore = trustScore;
    }

    public String getOwnerId() { return ownerId; }
    public int getTrustScore() { return trustScore; }
}
