package com.mpva.legal.domain.aggregate;

import com.mpva.legal.domain.event.LegalReviewApprovedEvent;
import com.mpva.legal.domain.event.LegalReviewRejectedEvent;
import com.mpva.shared.domain.AggregateRoot;
import com.mpva.shared.exception.BusinessRuleViolationException;
import jakarta.persistence.*;
import lombok.Getter;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Getter
@Entity
@Table(name = "legal_reviews", indexes = {
        @Index(name = "idx_lr_property_id", columnList = "property_id"),
        @Index(name = "idx_lr_verification_id", columnList = "verification_id"),
        @Index(name = "idx_lr_reviewer_id", columnList = "reviewer_id"),
        @Index(name = "idx_lr_status", columnList = "status")
})
public class LegalReview extends AggregateRoot {

    @Column(name = "property_id", nullable = false, length = 36)
    private String propertyId;

    @Column(name = "verification_id", nullable = false, length = 36)
    private String verificationId;

    @Column(name = "reviewer_id", length = 36)
    private String reviewerId;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 30)
    private LegalReviewStatus status;

    @Column(name = "ownership_valid")
    private Boolean ownershipValid;

    @Column(name = "has_encumbrance", nullable = false)
    private boolean hasEncumbrance = false;

    @Column(name = "encumbrance_details", columnDefinition = "TEXT")
    private String encumbranceDetails;

    @Column(name = "has_court_dispute", nullable = false)
    private boolean hasCourtDispute = false;

    @Column(name = "court_dispute_details", columnDefinition = "TEXT")
    private String courtDisputeDetails;

    @Column(name = "legal_remarks", columnDefinition = "TEXT")
    private String legalRemarks;

    @Column(name = "rejection_reason", columnDefinition = "TEXT")
    private String rejectionReason;

    @Column(name = "completed_at")
    private Instant completedAt;

    @ElementCollection
    @CollectionTable(name = "legal_review_encumbrances", joinColumns = @JoinColumn(name = "review_id"))
    @Column(name = "encumbrance", columnDefinition = "TEXT")
    private List<String> encumbrances = new ArrayList<>();

    protected LegalReview() {}

    public static LegalReview create(String propertyId, String verificationId) {
        LegalReview lr = new LegalReview();
        lr.propertyId = propertyId;
        lr.verificationId = verificationId;
        lr.status = LegalReviewStatus.PENDING;
        return lr;
    }

    public void assignReviewer(String reviewerId) {
        this.reviewerId = reviewerId;
        this.status = LegalReviewStatus.IN_REVIEW;
    }

    public void approve(boolean ownershipValid, boolean hasEncumbrance,
                         String encumbranceDetails, boolean hasCourtDispute,
                         String courtDisputeDetails, String legalRemarks) {
        if (status != LegalReviewStatus.IN_REVIEW) {
            throw new BusinessRuleViolationException("Legal review must be IN_REVIEW to approve");
        }
        this.ownershipValid = ownershipValid;
        this.hasEncumbrance = hasEncumbrance;
        this.encumbranceDetails = encumbranceDetails;
        this.hasCourtDispute = hasCourtDispute;
        this.courtDisputeDetails = courtDisputeDetails;
        this.legalRemarks = legalRemarks;
        this.status = LegalReviewStatus.APPROVED;
        this.completedAt = Instant.now();

        registerEvent(new LegalReviewApprovedEvent(getId(), verificationId, propertyId));
    }

    public void reject(String reason) {
        if (status != LegalReviewStatus.IN_REVIEW) {
            throw new BusinessRuleViolationException("Legal review must be IN_REVIEW to reject");
        }
        this.rejectionReason = reason;
        this.status = LegalReviewStatus.REJECTED;
        this.completedAt = Instant.now();

        registerEvent(new LegalReviewRejectedEvent(getId(), verificationId, propertyId, reason));
    }
}
