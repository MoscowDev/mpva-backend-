package com.mpva.notifications.domain;

import com.mpva.shared.domain.BaseEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;

@Getter
@Setter
@Entity
@Table(name = "notifications", indexes = {
        @Index(name = "idx_notif_recipient_id", columnList = "recipient_id"),
        @Index(name = "idx_notif_channel", columnList = "channel"),
        @Index(name = "idx_notif_status", columnList = "status"),
        @Index(name = "idx_notif_template", columnList = "template_key")
})
public class Notification extends BaseEntity {

    @Column(name = "recipient_id", length = 36)
    private String recipientId;

    @Column(name = "recipient_address", nullable = false, length = 255)
    private String recipientAddress;

    @Enumerated(EnumType.STRING)
    @Column(name = "channel", nullable = false, length = 10)
    private NotificationChannel channel;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 15)
    private NotificationStatus status;

    @Column(name = "subject", length = 255)
    private String subject;

    @Column(name = "template_key", length = 100)
    private String templateKey;

    @Column(name = "body", columnDefinition = "TEXT")
    private String body;

    @Column(name = "reference_id", length = 36)
    private String referenceId;

    @Column(name = "sent_at")
    private Instant sentAt;

    @Column(name = "failure_reason", length = 500)
    private String failureReason;

    @Column(name = "retry_count", nullable = false)
    private int retryCount = 0;

    public static Notification create(String recipientId, String recipientAddress,
                                       NotificationChannel channel, String subject,
                                       String body, String templateKey, String referenceId) {
        Notification n = new Notification();
        n.recipientId = recipientId;
        n.recipientAddress = recipientAddress;
        n.channel = channel;
        n.subject = subject;
        n.body = body;
        n.templateKey = templateKey;
        n.referenceId = referenceId;
        n.status = NotificationStatus.PENDING;
        return n;
    }

    public void markSent() {
        this.status = NotificationStatus.SENT;
        this.sentAt = Instant.now();
    }

    public void markFailed(String reason) {
        this.status = NotificationStatus.FAILED;
        this.failureReason = reason;
        this.retryCount++;
    }
}
