package com.mpva.property.domain.event;

import com.mpva.shared.domain.DomainEvent;

public class PropertyRejectedEvent extends DomainEvent {
    private final String ownerId;
    private final String reason;

    public PropertyRejectedEvent(String propertyId, String ownerId, String reason) {
        super(propertyId, "Property");
        this.ownerId = ownerId;
        this.reason = reason;
    }

    public String getOwnerId() { return ownerId; }
    public String getReason() { return reason; }
}
