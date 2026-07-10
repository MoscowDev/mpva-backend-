package com.mpva.claims.mapper;

import com.mpva.claims.application.dto.ClaimDtos;
import com.mpva.claims.domain.aggregate.ClaimStatus;
import com.mpva.claims.domain.aggregate.InsuranceClaim;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-07-03T22:41:42+0100",
    comments = "version: 1.5.5.Final, compiler: javac, environment: Java 24.0.2 (Oracle Corporation)"
)
@Component
public class ClaimsMapperImpl implements ClaimsMapper {

    @Override
    public ClaimDtos.ClaimResponse toResponse(InsuranceClaim claim) {
        if ( claim == null ) {
            return null;
        }

        String id = null;
        String claimNumber = null;
        String policyId = null;
        String propertyId = null;
        String ownerId = null;
        ClaimStatus status = null;
        BigDecimal claimAmount = null;
        BigDecimal approvedAmount = null;
        String claimDescription = null;
        LocalDate incidentDate = null;
        String reviewerId = null;
        String reviewNotes = null;
        String rejectionReason = null;
        String settlementReference = null;
        Instant resolvedAt = null;
        Instant createdAt = null;

        id = claim.getId();
        claimNumber = claim.getClaimNumber();
        policyId = claim.getPolicyId();
        propertyId = claim.getPropertyId();
        ownerId = claim.getOwnerId();
        status = claim.getStatus();
        claimAmount = claim.getClaimAmount();
        approvedAmount = claim.getApprovedAmount();
        claimDescription = claim.getClaimDescription();
        incidentDate = claim.getIncidentDate();
        reviewerId = claim.getReviewerId();
        reviewNotes = claim.getReviewNotes();
        rejectionReason = claim.getRejectionReason();
        settlementReference = claim.getSettlementReference();
        resolvedAt = claim.getResolvedAt();
        createdAt = claim.getCreatedAt();

        ClaimDtos.ClaimResponse claimResponse = new ClaimDtos.ClaimResponse( id, claimNumber, policyId, propertyId, ownerId, status, claimAmount, approvedAmount, claimDescription, incidentDate, reviewerId, reviewNotes, rejectionReason, settlementReference, resolvedAt, createdAt );

        return claimResponse;
    }
}
