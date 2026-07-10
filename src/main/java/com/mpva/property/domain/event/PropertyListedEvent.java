package com.mpva.property.domain.event;

import com.mpva.shared.domain.DomainEvent;

public class PropertyListedEvent extends DomainEvent {
    private final String ownerId;
    private final String title;
    private final Float price;

    public PropertyListedEvent(String propertyId, String ownerId, String title, Float price) {
        super(propertyId, "Property");
        this.ownerId = ownerId;
        this.title = title;
        this.price = price;
    }

    public String getOwnerId() { return ownerId; }
    public String getTitle() { return title; }
    public Float getPrice() { return price; }
}
