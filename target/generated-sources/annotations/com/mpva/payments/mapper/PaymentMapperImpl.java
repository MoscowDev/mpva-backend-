package com.mpva.payments.mapper;

import com.mpva.payments.application.dto.PaymentDtos;
import com.mpva.payments.domain.aggregate.Payment;
import com.mpva.payments.domain.aggregate.PaymentPurpose;
import com.mpva.payments.domain.aggregate.PaymentStatus;
import java.math.BigDecimal;
import java.time.Instant;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-07-03T22:41:42+0100",
    comments = "version: 1.5.5.Final, compiler: javac, environment: Java 24.0.2 (Oracle Corporation)"
)
@Component
public class PaymentMapperImpl implements PaymentMapper {

    @Override
    public PaymentDtos.PaymentResponse toResponse(Payment payment) {
        if ( payment == null ) {
            return null;
        }

        String id = null;
        String paymentReference = null;
        String userId = null;
        String entityId = null;
        PaymentPurpose purpose = null;
        PaymentStatus status = null;
        BigDecimal amount = null;
        String currency = null;
        String provider = null;
        String providerReference = null;
        String channel = null;
        String customerEmail = null;
        BigDecimal refundAmount = null;
        Instant completedAt = null;
        Instant expiresAt = null;
        Instant createdAt = null;

        id = payment.getId();
        paymentReference = payment.getPaymentReference();
        userId = payment.getUserId();
        entityId = payment.getEntityId();
        purpose = payment.getPurpose();
        status = payment.getStatus();
        amount = payment.getAmount();
        currency = payment.getCurrency();
        provider = payment.getProvider();
        providerReference = payment.getProviderReference();
        channel = payment.getChannel();
        customerEmail = payment.getCustomerEmail();
        refundAmount = payment.getRefundAmount();
        completedAt = payment.getCompletedAt();
        expiresAt = payment.getExpiresAt();
        createdAt = payment.getCreatedAt();

        PaymentDtos.PaymentResponse paymentResponse = new PaymentDtos.PaymentResponse( id, paymentReference, userId, entityId, purpose, status, amount, currency, provider, providerReference, channel, customerEmail, refundAmount, completedAt, expiresAt, createdAt );

        return paymentResponse;
    }
}
