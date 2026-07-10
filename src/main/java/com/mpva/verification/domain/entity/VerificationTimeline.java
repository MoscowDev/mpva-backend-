package com.mpva.verification.domain.entity;

import com.mpva.shared.domain.BaseEntity;
import com.mpva.verification.domain.aggregate.RequestStatus;
import jakarta.persistence.*;
import lombok.Getter;

import java.time.Instant;

@Getter
@Entity
@Table(name = "verification_timeline", indexes = {
        @Index(name = "idx_vt_verification_id", columnList = "verification_id"),
        @Index(name = "idx_vt_occurred_at", columnList = "occurred_at")
})
public class VerificationTimeline extends BaseEntity {

    @Column(name = "verification_id", nullable = false, length = 36)
    private String verificationId;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 40)
    private RequestStatus status;

    @Column(name = "actor_id", length = 36)
    private String actorId;

    @Column(name = "actor_name", length = 150)
    private String actorName;

    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes;

    @Column(name = "occurred_at", nullable = false)
    private Instant occurredAt;

    protected VerificationTimeline() {}

    public static VerificationTimeline record(String verificationId, RequestStatus status,
                                               String actorId, String actorName, String notes) {
        VerificationTimeline tl = new VerificationTimeline();
        tl.verificationId = verificationId;
        tl.status = status;
        tl.actorId = actorId;
        tl.actorName = actorName;
        tl.notes = notes;
        tl.occurredAt = Instant.now();
        return tl;
    }
}
