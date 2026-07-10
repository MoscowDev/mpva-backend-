package com.mpva.trustscore.infrastructure;

import com.mpva.trustscore.application.dto.TrustScoreDtos;
import com.mpva.trustscore.application.service.TrustScoreService;
import com.mpva.verification.domain.event.VerificationPassedEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Component
public class VerificationCompletedTrustScoreHandler {

    private final TrustScoreService trustScoreService;

    public VerificationCompletedTrustScoreHandler(TrustScoreService trustScoreService) {
        this.trustScoreService = trustScoreService;
    }

    @Async
    @EventListener
    @Transactional
    public void onVerificationPassed(VerificationPassedEvent event) {
        log.info("[TRUST SCORE] Triggering trust score calculation for property: {}", event.getPropertyId());
        // In a real deployment this would load the actual survey/legal/registry results.
        // Here we use sensible defaults that get recalculated with real data via the API.
        TrustScoreDtos.CalculateTrustScoreRequest request = new TrustScoreDtos.CalculateTrustScoreRequest(
                event.getPropertyId(), event.getAggregateId(), event.getOwnerId(),
                true, true, true, true, true, true, true, 3, false
        );
        try {
            trustScoreService.calculateAndSave(request);
        } catch (Exception e) {
            log.error("[TRUST SCORE] Failed to calculate for property {}: {}", event.getPropertyId(), e.getMessage());
        }
    }
}
