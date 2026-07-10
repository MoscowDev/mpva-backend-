package com.mpva.shared.domain;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class DomainEventPublisher {

    private final ApplicationEventPublisher publisher;

    public DomainEventPublisher(ApplicationEventPublisher publisher) {
        this.publisher = publisher;
    }

    public void publishAll(AggregateRoot aggregate) {
        List<DomainEvent> events = aggregate.getDomainEvents();
        events.forEach(publisher::publishEvent);
        aggregate.clearDomainEvents();
    }

    public void publish(DomainEvent event) {
        publisher.publishEvent(event);
    }
}
