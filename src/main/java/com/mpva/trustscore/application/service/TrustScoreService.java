package com.mpva.trustscore.application.service;

import com.mpva.shared.domain.DomainEventPublisher;
import com.mpva.shared.exception.ResourceNotFoundException;
import com.mpva.trustscore.application.dto.TrustScoreDtos;
import com.mpva.trustscore.domain.aggregate.RiskClassification;
import com.mpva.trustscore.domain.aggregate.TrustScore;
import com.mpva.trustscore.domain.aggregate.TrustScore.ScoreBreakdown;
import com.mpva.trustscore.domain.service.TrustScoreEngine;
import com.mpva.trustscore.infrastructure.persistence.TrustScoreRepository;
import com.mpva.trustscore.mapper.TrustScoreMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@Transactional
public class TrustScoreService {

    private final TrustScoreRepository trustScoreRepository;
    private final TrustScoreEngine scoringEngine;
    private final TrustScoreMapper mapper;
    private final DomainEventPublisher eventPublisher;

    public TrustScoreService(TrustScoreRepository trustScoreRepository, TrustScoreEngine scoringEngine,
                              TrustScoreMapper mapper, DomainEventPublisher eventPublisher) {
        this.trustScoreRepository = trustScoreRepository;
        this.scoringEngine = scoringEngine;
        this.mapper = mapper;
        this.eventPublisher = eventPublisher;
    }

    // @PreAuthorize("hasAuthority('PERMISSION_TRUST_SCORE_VIEW')") // Removed because it's called internally by async handlers
    public TrustScoreDtos.TrustScoreResponse calculateAndSave(TrustScoreDtos.CalculateTrustScoreRequest request) {
        ScoreBreakdown breakdown = scoringEngine.calculate(
                request.registryPassed(), request.ownerMatches(),
                request.legalApproved(), request.noEncumbrance(), request.noDispute(),
                request.boundaryVerified(), request.surveyPassed(),
                request.documentCount(), request.hasPriorHistory()
        );

        RiskClassification risk = scoringEngine.classify(breakdown.total());
        boolean eligible = scoringEngine.isInsuranceEligible(breakdown.total());

        TrustScore trustScore = trustScoreRepository
                .findByPropertyIdAndDeletedFalse(request.propertyId())
                .map(existing -> {
                    existing.recalculate(breakdown, risk, eligible);
                    return existing;
                })
                .orElseGet(() -> TrustScore.calculate(
                        request.propertyId(), request.verificationId(),
                        request.ownerId(), breakdown, risk, eligible));

        TrustScore saved = trustScoreRepository.save(trustScore);
        eventPublisher.publishAll(saved);

        log.info("[TRUST SCORE] Property {} scored {}/100, risk={}, eligible={}",
                request.propertyId(), breakdown.total(), risk, eligible);

        return mapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public TrustScoreDtos.TrustScoreResponse findByPropertyId(String propertyId) {
        return mapper.toResponse(
                trustScoreRepository.findByPropertyIdAndDeletedFalse(propertyId)
                        .orElseThrow(() -> new ResourceNotFoundException("TrustScore for property", propertyId))
        );
    }

    @Transactional(readOnly = true)
    public TrustScoreDtos.TrustScoreResponse findByVerificationId(String verificationId) {
        return mapper.toResponse(
                trustScoreRepository.findByVerificationIdAndDeletedFalse(verificationId)
                        .orElseThrow(() -> new ResourceNotFoundException("TrustScore for verification", verificationId))
        );
    }
}
