package com.mpva.property.infrastructure.event;

import com.mpva.escrow.domain.event.EscrowFundedEvent;
import com.mpva.escrow.domain.event.EscrowReleasedEvent;
import com.mpva.property.application.service.PropertyService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class PropertyEscrowEventHandler {

    private final PropertyService propertyService;

    public PropertyEscrowEventHandler(PropertyService propertyService) {
        this.propertyService = propertyService;
    }

    @Async
    @EventListener
    public void onEscrowFunded(EscrowFundedEvent event) {
        log.info("[PROPERTY EVENT] Escrow funded for property {}. Marking as IN_ESCROW.", event.getPropertyId());
        try {
            propertyService.markPropertyInEscrow(event.getPropertyId());
        } catch (Exception e) {
            log.error("[PROPERTY EVENT] Failed to mark property {} as IN_ESCROW: {}", event.getPropertyId(), e.getMessage());
        }
    }

    @Async
    @EventListener
    public void onEscrowReleased(EscrowReleasedEvent event) {
        log.info("[PROPERTY EVENT] Escrow released for property {}. Marking as SOLD.", event.getPropertyId());
        try {
            propertyService.markPropertySold(event.getPropertyId());
        } catch (Exception e) {
            log.error("[PROPERTY EVENT] Failed to mark property {} as SOLD: {}", event.getPropertyId(), e.getMessage());
        }
    }
}
