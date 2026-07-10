package com.mpva.payments.domain.event;

import com.mpva.payments.domain.aggregate.PaymentPurpose;
import com.mpva.shared.domain.DomainEvent;
import java.math.BigDecimal;

public class PaymentCompletedEvent extends DomainEvent {
    private final String paymentReference;
    private final String userId;
    private final String entityId;
    private final PaymentPurpose purpose;
    private final BigDecimal amount;

    public PaymentCompletedEvent(String paymentId, String paymentReference, String userId,
                                  String entityId, PaymentPurpose purpose, BigDecimal amount) {
        super(paymentId, "Payment");
        this.paymentReference = paymentReference;
        this.userId = userId;
        this.entityId = entityId;
        this.purpose = purpose;
        this.amount = amount;
    }

    public String getPaymentReference() { return paymentReference; }
    public String getUserId() { return userId; }
    public String getEntityId() { return entityId; }
    public PaymentPurpose getPurpose() { return purpose; }
    public BigDecimal getAmount() { return amount; }
}
