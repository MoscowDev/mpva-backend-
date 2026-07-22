package com.mpva.property.infrastructure;

import com.mpva.property.domain.aggregate.Property;
import com.mpva.property.infrastructure.persistence.PropertyRepository;
import com.mpva.shared.exception.ResourceNotFoundException;
import com.mpva.trustscore.domain.event.TrustScoreCalculatedEvent;
import com.mpva.verification.domain.event.VerificationFailedEvent;
import com.mpva.verification.domain.event.VerificationSubmittedEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Component
public class PropertyVerificationStatusHandler {

    private final PropertyRepository propertyRepository;

    public PropertyVerificationStatusHandler(PropertyRepository propertyRepository) {
        this.propertyRepository = propertyRepository;
    }

    @Async
    @EventListener
    @Transactional
    public void onVerificationSubmitted(VerificationSubmittedEvent event) {
        log.info("[PROPERTY] Received VerificationSubmittedEvent for property: {}", event.getPropertyId());
        Property property = propertyRepository.findByIdAndDeletedFalse(event.getPropertyId())
                .orElseThrow(() -> new ResourceNotFoundException("Property", event.getPropertyId()));
        
        property.startVerification(event.getReference());
        propertyRepository.save(property);
        log.info("[PROPERTY] Property {} status updated to UNDER_VERIFICATION with reference {}", 
                property.getId(), event.getReference());
    }

    @Async
    @EventListener
    @Transactional
    public void onTrustScoreCalculated(TrustScoreCalculatedEvent event) {
        log.info("[PROPERTY] Received TrustScoreCalculatedEvent for property: {}", event.getPropertyId());
        Property property = propertyRepository.findByIdAndDeletedFalse(event.getPropertyId())
                .orElseThrow(() -> new ResourceNotFoundException("Property", event.getPropertyId()));
        
        property.markVerified(event.getScore());
        propertyRepository.save(property);
        log.info("[PROPERTY] Property {} status updated to LISTED/VERIFIED with trust score {}", 
                property.getId(), event.getScore());
    }

    @Async
    @EventListener
    @Transactional
    public void onVerificationFailed(VerificationFailedEvent event) {
        log.info("[PROPERTY] Received VerificationFailedEvent for property: {}", event.getPropertyId());
        Property property = propertyRepository.findByIdAndDeletedFalse(event.getPropertyId())
                .orElseThrow(() -> new ResourceNotFoundException("Property", event.getPropertyId()));
        
        property.reject(event.getReason());
        propertyRepository.save(property);
        log.info("[PROPERTY] Property {} status updated to REJECTED. Reason: {}", 
                property.getId(), event.getReason());
    }
}
