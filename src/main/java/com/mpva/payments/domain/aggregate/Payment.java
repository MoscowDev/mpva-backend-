package com.mpva.payments.domain.aggregate;

import com.mpva.payments.domain.event.PaymentCompletedEvent;
import com.mpva.payments.domain.event.PaymentFailedEvent;
import com.mpva.payments.domain.event.RefundProcessedEvent;
import com.mpva.shared.domain.AggregateRoot;
import com.mpva.shared.exception.BusinessRuleViolationException;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Getter
@Setter
@Entity
@Table(name = "payments", indexes = {
        @Index(name = "idx_pay_reference", columnList = "payment_reference", unique = true),
        @Index(name = "idx_pay_user_id", columnList = "user_id"),
        @Index(name = "idx_pay_entity_id", columnList = "entity_id"),
        @Index(name = "idx_pay_status", columnList = "status"),
        @Index(name = "idx_pay_purpose", columnList = "purpose"),
        @Index(name = "idx_pay_provider_ref", columnList = "provider_reference")
})
public class Payment extends AggregateRoot {

    @Column(name = "payment_reference", nullable = false, unique = true, length = 50)
    private String paymentReference;

    @Column(name = "user_id", nullable = false, length = 36)
    private String userId;

    @Column(name = "entity_id", length = 36)
    private String entityId;

    @Enumerated(EnumType.STRING)
    @Column(name = "purpose", nullable = false, length = 30)
    private PaymentPurpose purpose;

    @Enumerated(EnumType.STRING)
    @Column(name = "payment_type", length = 50)
    private PaymentType type;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 25)
    private PaymentStatus status;

    @Column(name = "amount", nullable = false, precision = 19, scale = 2)
    private BigDecimal amount;

    @Column(name = "currency", nullable = false, length = 3)
    private String currency = "NGN";

    @Column(name = "provider", length = 50)
    private String provider;

    @Column(name = "provider_reference", length = 200)
    private String providerReference;

    @Column(name = "provider_reference", insertable = false, updatable = false)
    private String gatewayReference;

    @Column(name = "channel", length = 30)
    private String channel;

    @Column(name = "customer_email", length = 150)
    private String customerEmail;

    @Column(name = "refund_amount", precision = 19, scale = 2)
    private BigDecimal refundAmount;

    @Column(name = "refund_reason", length = 500)
    private String refundReason;

    @Column(name = "completed_at")
    private Instant completedAt;

    @Column(name = "expires_at")
    private Instant expiresAt;

    @Column(name = "metadata", columnDefinition = "TEXT")
    private String metadata;

    protected Payment() {}

    public static Payment initiate(String userId, String entityId, PaymentPurpose purpose,
                                    BigDecimal amount, String customerEmail, String provider,
                                    int timeoutMinutes) {
        Payment payment = new Payment();
        payment.paymentReference = "PAY-" + UUID.randomUUID().toString().substring(0, 12).toUpperCase();
        payment.userId = userId;
        payment.entityId = entityId;
        payment.purpose = purpose;
        payment.status = PaymentStatus.PENDING;
        payment.amount = amount;
        payment.customerEmail = customerEmail;
        payment.provider = provider;
        payment.expiresAt = Instant.now().plusSeconds(timeoutMinutes * 60L);
        return payment;
    }

    public void process() {
        this.status = PaymentStatus.PROCESSING;
    }

    public void markCompleted(String providerReference, String channel) {
        if (status != PaymentStatus.PENDING && status != PaymentStatus.PROCESSING) {
            throw new BusinessRuleViolationException("Cannot complete a payment in status: " + status);
        }
        this.providerReference = providerReference;
        this.channel = channel;
        this.status = PaymentStatus.COMPLETED;
        this.completedAt = Instant.now();

        registerEvent(new PaymentCompletedEvent(getId(), paymentReference, userId, entityId, purpose, amount));
    }

    public void markFailed(String reason) {
        this.status = PaymentStatus.FAILED;
        this.metadata = reason;

        registerEvent(new PaymentFailedEvent(getId(), paymentReference, userId, purpose, amount, reason));
    }

    public void processRefund(BigDecimal refundAmount, String reason) {
        if (status != PaymentStatus.COMPLETED) {
            throw new BusinessRuleViolationException("Only COMPLETED payments can be refunded");
        }
        if (refundAmount.compareTo(amount) > 0) {
            throw new BusinessRuleViolationException("Refund amount cannot exceed original payment amount");
        }
        this.refundAmount = refundAmount;
        this.refundReason = reason;
        this.status = refundAmount.compareTo(amount) == 0 ? PaymentStatus.REFUNDED : PaymentStatus.PARTIALLY_REFUNDED;

        registerEvent(new RefundProcessedEvent(getId(), paymentReference, userId, refundAmount, reason));
    }

    public boolean isExpired() {
        return expiresAt != null && Instant.now().isAfter(expiresAt);
    }
}
