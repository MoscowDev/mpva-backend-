package com.mpva.escrow.infrastructure.event;

import com.mpva.escrow.application.service.EscrowService;
import com.mpva.payments.domain.aggregate.PaymentPurpose;
import com.mpva.payments.domain.event.PaymentCompletedEvent;
import com.mpva.property.application.service.PropertyService;
import com.mpva.property.domain.aggregate.Property;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Slf4j
@Component
public class EscrowPaymentEventHandler {

    private final EscrowService escrowService;
    private final PropertyService propertyService;

    public EscrowPaymentEventHandler(EscrowService escrowService, PropertyService propertyService) {
        this.escrowService = escrowService;
        this.propertyService = propertyService;
    }

    @Async
    @EventListener
    public void onPaymentCompleted(PaymentCompletedEvent event) {
        if (event.getPurpose() == PaymentPurpose.PROPERTY_PURCHASE && event.getEntityId() != null) {
            log.info("[ESCROW EVENT] Processing property purchase payment {} for property {}", 
                    event.getPaymentReference(), event.getEntityId());
            
            try {
                // We need the seller (owner) of the property
                // Note: The entityId for PROPERTY_PURCHASE is the propertyId
                String propertyId = event.getEntityId();
                // We fetch property via propertyService to get ownerId
                String sellerId = propertyService.findById(propertyId).ownerId();
                
                String buyerId = event.getUserId();
                BigDecimal amount = event.getAmount();

                escrowService.createEscrow(propertyId, buyerId, sellerId, amount);
                log.info("[ESCROW EVENT] Escrow created successfully for property {}", propertyId);
            } catch (Exception e) {
                log.error("[ESCROW EVENT] Failed to create escrow for property {}: {}", event.getEntityId(), e.getMessage());
            }
        }
    }
}
