package com.mpva.verification.domain.aggregate;

import com.mpva.shared.domain.AggregateRoot;
import com.mpva.shared.exception.BusinessRuleViolationException;
import com.mpva.verification.domain.entity.VerificationTimeline;
import com.mpva.verification.domain.event.*;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import com.mpva.user.domain.aggregate.Buyer;
import com.mpva.property.domain.aggregate.Property;
import com.mpva.payments.domain.aggregate.Payment;
import com.mpva.document.domain.entity.Document;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

@Getter
@Entity
@Table(name = "verification_requests", indexes = {
        @Index(name = "idx_vr_property_id", columnList = "property_id"),
        @Index(name = "idx_vr_status", columnList = "status"),
        @Index(name = "idx_vr_reference", columnList = "reference", unique = true),
        @Index(name = "idx_vr_assigned_officer", columnList = "assigned_officer_id"),
        @Index(name = "idx_vr_due_date", columnList = "due_date")
})
public class VerificationRequest extends AggregateRoot {

    @Column(name = "reference", nullable = false, unique = true, length = 30)
    private String reference;

    @Column(name = "property_id", nullable = false, length = 36)
    private String propertyId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "property_id", insertable = false, updatable = false)
    private Property property;

    @Column(name = "owner_id", nullable = false, length = 36)
    private String ownerId;

    @Column(name = "buyer_id", length = 36)
    private String buyerId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "buyer_id", insertable = false, updatable = false)
    private Buyer buyer;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "payment_id")
    private Payment payment;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 40)
    private RequestStatus status;

    @Column(name = "trust_score")
    private Float trustScore;

    @OneToMany(mappedBy = "verificationRequest", cascade = CascadeType.ALL)
    private List<Document> documents = new ArrayList<>();

    @Enumerated(EnumType.STRING)
    @Column(name = "priority", nullable = false, length = 20)
    private VerificationPriority priority;

    @Column(name = "assigned_officer_id", length = 36)
    private String assignedOfficerId;

    @Column(name = "assigned_at")
    private Instant assignedAt;

    @Column(name = "due_date")
    private Instant dueDate;

    @Column(name = "completed_at")
    private Instant completedAt;

    @Column(name = "outcome_notes", columnDefinition = "TEXT")
    private String outcomeNotes;

    @Column(name = "failure_reason", columnDefinition = "TEXT")
    private String failureReason;

    @Column(name = "survey_completed", nullable = false)
    private boolean surveyCompleted = false;

    @Column(name = "legal_review_completed", nullable = false)
    private boolean legalReviewCompleted = false;

    @Column(name = "registry_check_completed", nullable = false)
    private boolean registryCheckCompleted = false;

    @Column(name = "escalation_count", nullable = false)
    private int escalationCount = 0;

    @Column(name = "escalation_reason", columnDefinition = "TEXT")
    private String escalationReason;

    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @JoinColumn(name = "verification_id")
    private List<VerificationTimeline> timeline = new ArrayList<>();

    protected VerificationRequest() {}

    // ── Factory ──────────────────────────────────────────────────────────────

    public static VerificationRequest create(String propertyId, String buyerId, String ownerId,
                                              VerificationPriority priority, int slaDurationHours) {
        VerificationRequest vr = new VerificationRequest();
        vr.setId(UUID.randomUUID().toString());
        vr.reference = generateReference();
        vr.propertyId = propertyId;
        vr.buyerId = buyerId;
        vr.ownerId = ownerId;
        vr.status = RequestStatus.PENDING;
        vr.priority = priority;
        vr.dueDate = Instant.now().plusSeconds(slaDurationHours * 3600L);

        vr.addTimeline(RequestStatus.PENDING, null, "SYSTEM", "Verification request created");
        vr.registerEvent(new VerificationSubmittedEvent(vr.getId(), vr.reference, propertyId, buyerId != null ? buyerId : ownerId));
        return vr;
    }

    // ── Business Behaviour ───────────────────────────────────────────────────

    public void assign(String officerId, String officerName) {
        if (status != RequestStatus.PENDING && status != RequestStatus.ESCALATED) {
            throw new BusinessRuleViolationException("Only PENDING or ESCALATED verifications can be assigned");
        }
        this.assignedOfficerId = officerId;
        this.assignedAt = Instant.now();
        this.status = RequestStatus.ASSIGNED;

        addTimeline(RequestStatus.ASSIGNED, officerId, officerName, "Assigned to officer: " + officerName);
        registerEvent(new VerificationAssignedEvent(getId(), reference, propertyId, officerId));
    }

    public void startReview(String officerId) {
        assertAssignedTo(officerId);
        this.status = RequestStatus.IN_PROGRESS;
        addTimeline(RequestStatus.IN_PROGRESS, officerId, officerId, "Review started");
    }

    public void markSurveyCompleted(String officerId, String notes) {
        assertAssignedTo(officerId);
        this.surveyCompleted = true;
        addTimeline(RequestStatus.SURVEY_COMPLETED, officerId, officerId, notes);
        registerEvent(new SurveyCompletedEvent(getId(), reference, propertyId));
        advanceIfPossible();
    }

    public void markLegalReviewCompleted(String officerId, String notes) {
        assertAssignedTo(officerId);
        this.legalReviewCompleted = true;
        addTimeline(RequestStatus.LEGAL_REVIEW_COMPLETED, officerId, officerId, notes);
        registerEvent(new LegalReviewCompletedEvent(getId(), reference, propertyId));
        advanceIfPossible();
    }

    public void markRegistryCheckCompleted(String officerId, String notes) {
        assertAssignedTo(officerId);
        this.registryCheckCompleted = true;
        addTimeline(RequestStatus.REGISTRY_CHECK_COMPLETED, officerId, officerId, notes);
        registerEvent(new RegistryCheckCompletedEvent(getId(), reference, propertyId));
        advanceIfPossible();
    }

    public void complete(String officerId, String outcomeNotes) {
        if (!allStepsCompleted()) {
            throw new BusinessRuleViolationException("All verification steps must be completed before marking as complete");
        }
        this.status = RequestStatus.COMPLETED;
        this.completedAt = Instant.now();
        this.outcomeNotes = outcomeNotes;

        addTimeline(RequestStatus.COMPLETED, officerId, officerId, outcomeNotes);
        registerEvent(new VerificationPassedEvent(getId(), reference, propertyId, ownerId));
    }

    public void fail(String officerId, String reason) {
        this.status = RequestStatus.FAILED;
        this.failureReason = reason;
        this.completedAt = Instant.now();

        addTimeline(RequestStatus.FAILED, officerId, officerId, reason);
        registerEvent(new VerificationFailedEvent(getId(), reference, propertyId, ownerId, reason));
    }

    public void escalate(String escalatedBy, String reason) {
        if (status == RequestStatus.COMPLETED || status == RequestStatus.FAILED) {
            throw new BusinessRuleViolationException("Completed or failed verifications cannot be escalated");
        }
        this.escalationCount++;
        this.escalationReason = reason;
        this.status = RequestStatus.ESCALATED;

        addTimeline(RequestStatus.ESCALATED, escalatedBy, escalatedBy, reason);
        registerEvent(new VerificationEscalatedEvent(getId(), reference, propertyId, ownerId, reason));
    }

    public void cancel(String cancelledBy, String reason) {
        if (status == RequestStatus.COMPLETED) {
            throw new BusinessRuleViolationException("Completed verifications cannot be cancelled");
        }
        this.status = RequestStatus.CANCELLED;
        addTimeline(RequestStatus.CANCELLED, cancelledBy, cancelledBy, reason);
    }

    // ── Internal Helpers ─────────────────────────────────────────────────────

    private void advanceIfPossible() {
        if (allStepsCompleted()) {
            this.status = RequestStatus.COMPLETED;
        } else if (surveyCompleted) {
            this.status = RequestStatus.SURVEY_COMPLETED;
        } else if (legalReviewCompleted) {
            this.status = RequestStatus.LEGAL_REVIEW_COMPLETED;
        } else if (registryCheckCompleted) {
            this.status = RequestStatus.REGISTRY_CHECK_COMPLETED;
        }
    }

    private boolean allStepsCompleted() {
        return surveyCompleted && legalReviewCompleted && registryCheckCompleted;
    }

    private void assertAssignedTo(String officerId) {
        if (!officerId.equals(this.assignedOfficerId)) {
            throw new BusinessRuleViolationException("This verification is not assigned to the requesting officer");
        }
    }

    private void addTimeline(RequestStatus status, String actorId, String actorName, String notes) {
        timeline.add(VerificationTimeline.record(getId(), status, actorId, actorName, notes));
    }

    public List<VerificationTimeline> getTimeline() {
        return Collections.unmodifiableList(timeline);
    }

    public void submit() {
        this.status = RequestStatus.PENDING;
        registerEvent(new VerificationSubmittedEvent(getId(), reference, propertyId, buyerId != null ? buyerId : ownerId));
    }

    public void generateReport() {
        // Business logic or event to generate report
    }

    private static String generateReference() {
        return "VR-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }
}
