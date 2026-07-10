package com.mpva.claims.domain.aggregate;

import com.mpva.claims.domain.event.ClaimApprovedEvent;
import com.mpva.claims.domain.event.ClaimRejectedEvent;
import com.mpva.claims.domain.event.ClaimSubmittedEvent;
import com.mpva.claims.domain.event.InsuranceClaimFiledEvent;
import com.mpva.shared.domain.AggregateRoot;
import com.mpva.shared.exception.BusinessRuleViolationException;
import jakarta.persistence.*;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.Instant;

import lombok.Getter;
import lombok.Setter;
import com.mpva.insurance.domain.aggregate.InsurancePolicy;

@Getter
@Setter
@Entity
@Table(name = "insurance_claims", indexes = {
        @Index(name = "idx_ic_policy_id", columnList = "policy_id"),
        @Index(name = "idx_ic_property_id", columnList = "property_id"),
        @Index(name = "idx_ic_owner_id", columnList = "owner_id"),
        @Index(name = "idx_ic_status", columnList = "status"),
        @Index(name = "idx_ic_claim_number", columnList = "claim_number", unique = true)
})
public class InsuranceClaim extends AggregateRoot {

    @Column(name = "claim_number", nullable = false, unique = true, length = 30)
    private String claimNumber;

    @Column(name = "policy_id", nullable = false, length = 36)
    private String policyId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "policy_id", insertable = false, updatable = false)
    private InsurancePolicy policy;

    @Column(name = "property_id", nullable = false, length = 36)
    private String propertyId;

    @Column(name = "owner_id", nullable = false, length = 36)
    private String ownerId;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private ClaimStatus status;

    @Column(name = "claim_amount", nullable = false, precision = 19, scale = 2)
    private BigDecimal claimAmount;

    @Column(name = "approved_amount", precision = 19, scale = 2)
    private BigDecimal approvedAmount;

    @Column(name = "approved_amount", insertable = false, updatable = false)
    private Float compensationAmount;

    @Column(name = "claim_description", nullable = false, columnDefinition = "TEXT")
    private String claimDescription;

    @Column(name = "claim_description", insertable = false, updatable = false)
    private String description;

    @Column(name = "incident_date", nullable = false)
    private java.time.LocalDate incidentDate;

    @Column(name = "reviewer_id", length = 36)
    private String reviewerId;

    @Column(name = "review_notes", columnDefinition = "TEXT")
    private String reviewNotes;

    @Column(name = "rejection_reason", columnDefinition = "TEXT")
    private String rejectionReason;

    @Column(name = "settlement_reference", length = 100)
    private String settlementReference;

    @Column(name = "resolved_at")
    private Instant resolvedAt;

    protected InsuranceClaim() {}

    public static InsuranceClaim submit(String policyId, String propertyId, String ownerId,
                                         BigDecimal claimAmount, String claimDescription,
                                         java.time.LocalDate incidentDate) {
        InsuranceClaim claim = new InsuranceClaim();
        claim.claimNumber = "CLM-" + java.util.UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        claim.policyId = policyId;
        claim.propertyId = propertyId;
        claim.ownerId = ownerId;
        claim.claimAmount = claimAmount;
        claim.claimDescription = claimDescription;
        claim.incidentDate = incidentDate;
        claim.status = ClaimStatus.SUBMITTED;

        claim.registerEvent(new ClaimSubmittedEvent(claim.getId(), claim.claimNumber, policyId, ownerId, claimAmount));
        return claim;
    }

    public void file() {
        this.status = ClaimStatus.SUBMITTED;
        registerEvent(new InsuranceClaimFiledEvent(getId(), policyId, claimDescription));
    }

    public void startReview(String reviewerId) {
        if (status != ClaimStatus.SUBMITTED) throw new BusinessRuleViolationException("Only SUBMITTED claims can be reviewed");
        this.reviewerId = reviewerId;
        this.status = ClaimStatus.UNDER_REVIEW;
    }

    public void approve(String reviewerId, BigDecimal approvedAmount, String notes) {
        if (status != ClaimStatus.UNDER_REVIEW) throw new BusinessRuleViolationException("Only UNDER_REVIEW claims can be approved");
        this.reviewerId = reviewerId;
        this.approvedAmount = approvedAmount;
        this.reviewNotes = notes;
        this.status = ClaimStatus.APPROVED;
        this.resolvedAt = Instant.now();

        registerEvent(new ClaimApprovedEvent(getId(), claimNumber, policyId, ownerId, approvedAmount));
    }

    public void reject(String reviewerId, String reason) {
        if (status != ClaimStatus.UNDER_REVIEW) throw new BusinessRuleViolationException("Only UNDER_REVIEW claims can be rejected");
        this.reviewerId = reviewerId;
        this.rejectionReason = reason;
        this.status = ClaimStatus.REJECTED;
        this.resolvedAt = Instant.now();

        registerEvent(new ClaimRejectedEvent(getId(), claimNumber, policyId, ownerId, reason));
    }

    public void settle(String settlementReference) {
        if (status != ClaimStatus.APPROVED) throw new BusinessRuleViolationException("Only APPROVED claims can be settled");
        this.settlementReference = settlementReference;
        this.status = ClaimStatus.SETTLED;
    }

    public void withdraw() {
        if (status == ClaimStatus.APPROVED || status == ClaimStatus.SETTLED) {
            throw new BusinessRuleViolationException("Approved or settled claims cannot be withdrawn");
        }
        this.status = ClaimStatus.WITHDRAWN;
    }
}
