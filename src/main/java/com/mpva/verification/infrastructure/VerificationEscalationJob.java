package com.mpva.verification.infrastructure;

import com.mpva.shared.domain.DomainEventPublisher;
import com.mpva.verification.infrastructure.persistence.VerificationRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Slf4j
@Component
public class VerificationEscalationJob {

    private final VerificationRepository verificationRepository;
    private final DomainEventPublisher eventPublisher;

    public VerificationEscalationJob(VerificationRepository verificationRepository,
                                      DomainEventPublisher eventPublisher) {
        this.verificationRepository = verificationRepository;
        this.eventPublisher = eventPublisher;
    }

    @Scheduled(cron = "0 0 * * * *") // every hour
    @Transactional
    public void escalateOverdue() {
        verificationRepository.findOverdue(Instant.now()).forEach(vr -> {
            try {
                vr.escalate("SYSTEM", "Automatically escalated: SLA breach detected");
                verificationRepository.save(vr);
                eventPublisher.publishAll(vr);
                log.info("[ESCALATION] Auto-escalated verification: {}", vr.getReference());
            } catch (Exception e) {
                log.warn("[ESCALATION] Could not escalate {}: {}", vr.getReference(), e.getMessage());
            }
        });
    }
}
