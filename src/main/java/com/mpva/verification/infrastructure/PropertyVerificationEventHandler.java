package com.mpva.verification.infrastructure;

import com.mpva.property.domain.event.PropertySubmittedEvent;
import com.mpva.shared.domain.DomainEventPublisher;
import com.mpva.shared.exception.ResourceNotFoundException;
import com.mpva.survey.domain.event.SurveyInspectionCompletedEvent;
import com.mpva.legal.domain.event.LegalReviewApprovedEvent;
import com.mpva.legal.domain.event.LegalReviewRejectedEvent;
import com.mpva.registry.domain.event.RegistryCheckCompletedEvent;
import com.mpva.registry.domain.aggregate.RegistryCheckStatus;
import com.mpva.verification.domain.aggregate.VerificationPriority;
import com.mpva.verification.domain.aggregate.VerificationRequest;
import com.mpva.verification.infrastructure.persistence.VerificationRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Component
public class PropertyVerificationEventHandler {

    private final VerificationRepository verificationRepository;
    private final DomainEventPublisher eventPublisher;

    public PropertyVerificationEventHandler(VerificationRepository verificationRepository,
                                             DomainEventPublisher eventPublisher) {
        this.verificationRepository = verificationRepository;
        this.eventPublisher = eventPublisher;
    }

    @Async
    @EventListener
    @Transactional
    public void onPropertySubmitted(PropertySubmittedEvent event) {
        // Auto-create a standard verification request when property is submitted
        VerificationRequest vr = VerificationRequest.create(
                event.getAggregateId(), null, event.getOwnerId(),
                VerificationPriority.STANDARD, 72
        );
        verificationRepository.save(vr);
        eventPublisher.publishAll(vr);
        log.info("[VERIFICATION] Auto-created verification {} for property {}", vr.getReference(), event.getAggregateId());
    }

    @Async
    @EventListener
    @Transactional
    public void onSurveyCompleted(SurveyInspectionCompletedEvent event) {
        log.info("[VERIFICATION] Survey completed event received for verification: {}", event.getVerificationId());
        VerificationRequest vr = verificationRepository.findById(event.getVerificationId())
                .orElseThrow(() -> new ResourceNotFoundException("VerificationRequest", event.getVerificationId()));

        vr.markSurveyCompleted("SYSTEM", "Survey Inspection completed. Boundary verified: " + event.isBoundaryVerified());
        
        if (!event.isBoundaryVerified()) {
            vr.escalate("SYSTEM", "Survey Inspection reported boundary not verified.");
            verificationRepository.save(vr);
            eventPublisher.publishAll(vr);
            log.info("[VERIFICATION] Verification request escalated due to survey boundary discrepancy.");
        } else {
            checkAndComplete(vr);
        }
    }

    @Async
    @EventListener
    @Transactional
    public void onLegalReviewApproved(LegalReviewApprovedEvent event) {
        log.info("[VERIFICATION] Legal review approved event received for verification: {}", event.getVerificationId());
        VerificationRequest vr = verificationRepository.findById(event.getVerificationId())
                .orElseThrow(() -> new ResourceNotFoundException("VerificationRequest", event.getVerificationId()));

        vr.markLegalReviewCompleted("SYSTEM", "Legal Review completed and approved.");
        checkAndComplete(vr);
    }

    @Async
    @EventListener
    @Transactional
    public void onLegalReviewRejected(LegalReviewRejectedEvent event) {
        log.info("[VERIFICATION] Legal review rejected event received for verification: {}", event.getVerificationId());
        VerificationRequest vr = verificationRepository.findById(event.getVerificationId())
                .orElseThrow(() -> new ResourceNotFoundException("VerificationRequest", event.getVerificationId()));

        vr.fail("SYSTEM", "Legal Review rejected: " + event.getReason());
        verificationRepository.save(vr);
        eventPublisher.publishAll(vr);
        log.info("[VERIFICATION] Verification failed due to Legal Review rejection.");
    }

    @Async
    @EventListener
    @Transactional
    public void onRegistryCheckCompleted(RegistryCheckCompletedEvent event) {
        log.info("[VERIFICATION] Registry check completed event received for verification: {}", event.getVerificationId());
        VerificationRequest vr = verificationRepository.findById(event.getVerificationId())
                .orElseThrow(() -> new ResourceNotFoundException("VerificationRequest", event.getVerificationId()));

        if (event.getOutcome() == RegistryCheckStatus.VERIFIED || event.getOutcome() == RegistryCheckStatus.COMPLETED) {
            vr.markRegistryCheckCompleted("SYSTEM", "Registry Check completed successfully. Status: " + event.getOutcome());
            checkAndComplete(vr);
        } else if (event.getOutcome() == RegistryCheckStatus.DISCREPANCY || event.getOutcome() == RegistryCheckStatus.MANUAL_REVIEW_REQUIRED) {
            vr.markRegistryCheckCompleted("SYSTEM", "Registry Check completed with warnings. Status: " + event.getOutcome());
            vr.escalate("SYSTEM", "Registry Check flagged warnings: " + event.getOutcome());
            verificationRepository.save(vr);
            eventPublisher.publishAll(vr);
            log.info("[VERIFICATION] Verification request escalated due to registry warning.");
        } else {
            vr.fail("SYSTEM", "Registry Check failed. Status: " + event.getOutcome());
            verificationRepository.save(vr);
            eventPublisher.publishAll(vr);
            log.info("[VERIFICATION] Verification failed due to Registry Check failure.");
        }
    }

    private void checkAndComplete(VerificationRequest vr) {
        if (vr.isSurveyCompleted() && vr.isLegalReviewCompleted() && vr.isRegistryCheckCompleted()) {
            vr.complete("SYSTEM", "All verification steps (Survey, Legal, Registry) completed successfully.");
            log.info("[VERIFICATION] Auto-completed verification {} successfully.", vr.getReference());
        }
        verificationRepository.save(vr);
        eventPublisher.publishAll(vr);
    }
}
