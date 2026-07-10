package com.mpva.property.domain.event;

import com.mpva.property.domain.aggregate.PropertyStatus;
import com.mpva.shared.domain.DomainEvent;

public class PropertyStatusChangedEvent extends DomainEvent {
    private final PropertyStatus previousStatus;
    private final PropertyStatus newStatus;
    private final String reason;

    public PropertyStatusChangedEvent(String propertyId, PropertyStatus previousStatus,
                                       PropertyStatus newStatus, String reason) {
        super(propertyId, "Property");
        this.previousStatus = previousStatus;
        this.newStatus = newStatus;
        this.reason = reason;
    }

    public PropertyStatus getPreviousStatus() { return previousStatus; }
    public PropertyStatus getNewStatus() { return newStatus; }
    public String getReason() { return reason; }
}
