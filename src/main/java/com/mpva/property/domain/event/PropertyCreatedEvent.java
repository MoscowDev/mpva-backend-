package com.mpva.property.domain.event;

import com.mpva.shared.domain.DomainEvent;

public class PropertyCreatedEvent extends DomainEvent {
    private final String ownerId;
    private final String title;

    public PropertyCreatedEvent(String propertyId, String ownerId, String title) {
        super(propertyId, "Property");
        this.ownerId = ownerId;
        this.title = title;
    }

    public String getOwnerId() { return ownerId; }
    public String getTitle() { return title; }
}
