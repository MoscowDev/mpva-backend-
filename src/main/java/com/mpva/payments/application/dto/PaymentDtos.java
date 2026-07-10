package com.mpva.payments.application.dto;

import com.mpva.payments.domain.aggregate.PaymentPurpose;
import com.mpva.payments.domain.aggregate.PaymentStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.time.Instant;

public final class PaymentDtos {

    private PaymentDtos() {}

    public record InitiatePaymentRequest(
            @NotBlank String userId,
            String entityId,
            @NotNull PaymentPurpose purpose,
            @NotNull @Positive BigDecimal amount,
            @NotBlank String customerEmail,
            String provider
    ) {}

    public record WebhookPayload(
            @NotBlank String event,
            @NotBlank String reference,
            String providerReference,
            String channel,
            BigDecimal amount,
            String status,
            String reason
    ) {}

    public record RefundRequest(
            @NotNull @Positive BigDecimal refundAmount,
            @NotBlank String reason
    ) {}

    public record PaymentResponse(
            String id,
            String paymentReference,
            String userId,
            String entityId,
            PaymentPurpose purpose,
            PaymentStatus status,
            BigDecimal amount,
            String currency,
            String provider,
            String providerReference,
            String channel,
            String customerEmail,
            BigDecimal refundAmount,
            Instant completedAt,
            Instant expiresAt,
            Instant createdAt
    ) {}
}
