package com.mpva.legal.mapper;

import com.mpva.legal.application.dto.LegalDtos;
import com.mpva.legal.domain.aggregate.LegalReview;
import com.mpva.legal.domain.aggregate.LegalReviewStatus;
import java.time.Instant;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-07-03T22:41:42+0100",
    comments = "version: 1.5.5.Final, compiler: javac, environment: Java 24.0.2 (Oracle Corporation)"
)
@Component
public class LegalMapperImpl implements LegalMapper {

    @Override
    public LegalDtos.LegalReviewResponse toResponse(LegalReview review) {
        if ( review == null ) {
            return null;
        }

        String id = null;
        String propertyId = null;
        String verificationId = null;
        String reviewerId = null;
        LegalReviewStatus status = null;
        Boolean ownershipValid = null;
        boolean hasEncumbrance = false;
        String encumbranceDetails = null;
        boolean hasCourtDispute = false;
        String courtDisputeDetails = null;
        String legalRemarks = null;
        String rejectionReason = null;
        Instant completedAt = null;
        Instant createdAt = null;

        id = review.getId();
        propertyId = review.getPropertyId();
        verificationId = review.getVerificationId();
        reviewerId = review.getReviewerId();
        status = review.getStatus();
        ownershipValid = review.getOwnershipValid();
        hasEncumbrance = review.isHasEncumbrance();
        encumbranceDetails = review.getEncumbranceDetails();
        hasCourtDispute = review.isHasCourtDispute();
        courtDisputeDetails = review.getCourtDisputeDetails();
        legalRemarks = review.getLegalRemarks();
        rejectionReason = review.getRejectionReason();
        completedAt = review.getCompletedAt();
        createdAt = review.getCreatedAt();

        LegalDtos.LegalReviewResponse legalReviewResponse = new LegalDtos.LegalReviewResponse( id, propertyId, verificationId, reviewerId, status, ownershipValid, hasEncumbrance, encumbranceDetails, hasCourtDispute, courtDisputeDetails, legalRemarks, rejectionReason, completedAt, createdAt );

        return legalReviewResponse;
    }
}
