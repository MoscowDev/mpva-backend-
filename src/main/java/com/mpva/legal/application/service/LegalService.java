package com.mpva.legal.application.service;

import com.mpva.legal.application.dto.LegalDtos;
import com.mpva.legal.domain.aggregate.LegalReview;
import com.mpva.legal.infrastructure.persistence.LegalReviewRepository;
import com.mpva.legal.mapper.LegalMapper;
import com.mpva.shared.domain.DomainEventPublisher;
import com.mpva.shared.exception.ResourceNotFoundException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@Transactional
public class LegalService {

    private final LegalReviewRepository legalReviewRepository;
    private final LegalMapper legalMapper;
    private final DomainEventPublisher eventPublisher;

    public LegalService(LegalReviewRepository legalReviewRepository, LegalMapper legalMapper,
                         DomainEventPublisher eventPublisher) {
        this.legalReviewRepository = legalReviewRepository;
        this.legalMapper = legalMapper;
        this.eventPublisher = eventPublisher;
    }

    @PreAuthorize("hasAuthority('PERMISSION_VERIFICATION_ASSIGN')")
    public LegalDtos.LegalReviewResponse createReview(LegalDtos.CreateLegalReviewRequest request) {
        LegalReview review = LegalReview.create(request.propertyId(), request.verificationId());
        return legalMapper.toResponse(legalReviewRepository.save(review));
    }

    @Transactional(readOnly = true)
    public LegalDtos.LegalReviewResponse findByVerificationId(String verificationId) {
        return legalMapper.toResponse(
                legalReviewRepository.findByVerificationIdAndDeletedFalse(verificationId)
                        .orElseThrow(() -> new ResourceNotFoundException("LegalReview for verification", verificationId))
        );
    }

    @PreAuthorize("hasAuthority('PERMISSION_LEGAL_REVIEW')")
    public LegalDtos.LegalReviewResponse assignReviewer(String reviewId, LegalDtos.AssignReviewerRequest request) {
        LegalReview review = getReview(reviewId);
        review.assignReviewer(request.reviewerId());
        return legalMapper.toResponse(legalReviewRepository.save(review));
    }

    @PreAuthorize("hasAuthority('PERMISSION_LEGAL_APPROVE')")
    public LegalDtos.LegalReviewResponse approve(String reviewId, LegalDtos.ApprovalRequest request) {
        LegalReview review = getReview(reviewId);
        review.approve(request.ownershipValid(), request.hasEncumbrance(), request.encumbranceDetails(),
                request.hasCourtDispute(), request.courtDisputeDetails(), request.legalRemarks());
        LegalReview saved = legalReviewRepository.save(review);
        eventPublisher.publishAll(saved);
        return legalMapper.toResponse(saved);
    }

    @PreAuthorize("hasAuthority('PERMISSION_LEGAL_APPROVE')")
    public LegalDtos.LegalReviewResponse reject(String reviewId, LegalDtos.RejectionRequest request) {
        LegalReview review = getReview(reviewId);
        review.reject(request.reason());
        LegalReview saved = legalReviewRepository.save(review);
        eventPublisher.publishAll(saved);
        return legalMapper.toResponse(saved);
    }

    private LegalReview getReview(String id) {
        return legalReviewRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("LegalReview", id));
    }
}
