package com.mpva.claims.application.service;

import com.mpva.claims.application.dto.ClaimDtos;
import com.mpva.claims.domain.aggregate.InsuranceClaim;
import com.mpva.claims.infrastructure.persistence.ClaimsRepository;
import com.mpva.claims.mapper.ClaimsMapper;
import com.mpva.shared.api.PagedResponse;
import com.mpva.shared.domain.DomainEventPublisher;
import com.mpva.shared.exception.ResourceNotFoundException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@Transactional
public class ClaimsService {

    private final ClaimsRepository claimsRepository;
    private final ClaimsMapper claimsMapper;
    private final DomainEventPublisher eventPublisher;

    public ClaimsService(ClaimsRepository claimsRepository, ClaimsMapper claimsMapper,
                          DomainEventPublisher eventPublisher) {
        this.claimsRepository = claimsRepository;
        this.claimsMapper = claimsMapper;
        this.eventPublisher = eventPublisher;
    }

    @PreAuthorize("hasAuthority('PERMISSION_CLAIM_SUBMIT')")
    public ClaimDtos.ClaimResponse submitClaim(ClaimDtos.SubmitClaimRequest request) {
        InsuranceClaim claim = InsuranceClaim.submit(
                request.policyId(), request.propertyId(), request.ownerId(),
                request.claimAmount(), request.claimDescription(), request.incidentDate()
        );
        InsuranceClaim saved = claimsRepository.save(claim);
        eventPublisher.publishAll(saved);
        log.info("[CLAIMS] Claim submitted: {}", saved.getClaimNumber());
        return claimsMapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public ClaimDtos.ClaimResponse findById(String claimId) {
        return claimsMapper.toResponse(getClaim(claimId));
    }

    @Transactional(readOnly = true)
    public PagedResponse<ClaimDtos.ClaimResponse> findByOwner(String ownerId, Pageable pageable) {
        return PagedResponse.from(claimsRepository.findAllByOwnerIdAndDeletedFalse(ownerId, pageable)
                .map(claimsMapper::toResponse));
    }

    @PreAuthorize("hasAuthority('PERMISSION_CLAIM_REVIEW')")
    public ClaimDtos.ClaimResponse startReview(String claimId, String reviewerId) {
        InsuranceClaim claim = getClaim(claimId);
        claim.startReview(reviewerId);
        return claimsMapper.toResponse(claimsRepository.save(claim));
    }

    @PreAuthorize("hasAuthority('PERMISSION_CLAIM_APPROVE')")
    public ClaimDtos.ClaimResponse approve(String claimId, ClaimDtos.ReviewDecisionRequest request) {
        InsuranceClaim claim = getClaim(claimId);
        claim.approve(request.reviewerId(), request.approvedAmount(), request.notes());
        InsuranceClaim saved = claimsRepository.save(claim);
        eventPublisher.publishAll(saved);
        return claimsMapper.toResponse(saved);
    }

    @PreAuthorize("hasAuthority('PERMISSION_CLAIM_REJECT')")
    public ClaimDtos.ClaimResponse reject(String claimId, ClaimDtos.RejectionRequest request) {
        InsuranceClaim claim = getClaim(claimId);
        claim.reject(request.reviewerId(), request.reason());
        InsuranceClaim saved = claimsRepository.save(claim);
        eventPublisher.publishAll(saved);
        return claimsMapper.toResponse(saved);
    }

    @PreAuthorize("hasAuthority('PERMISSION_CLAIM_APPROVE')")
    public ClaimDtos.ClaimResponse settle(String claimId, ClaimDtos.SettlementRequest request) {
        InsuranceClaim claim = getClaim(claimId);
        claim.settle(request.settlementReference());
        return claimsMapper.toResponse(claimsRepository.save(claim));
    }

    private InsuranceClaim getClaim(String id) {
        return claimsRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("InsuranceClaim", id));
    }
}
