package com.mpva.payments.domain.event;

import com.mpva.payments.domain.aggregate.PaymentPurpose;
import com.mpva.shared.domain.DomainEvent;
import java.math.BigDecimal;

public class PaymentFailedEvent extends DomainEvent {
    private final String paymentReference;
    private final String userId;
    private final PaymentPurpose purpose;
    private final BigDecimal amount;
    private final String reason;

    public PaymentFailedEvent(String paymentId, String paymentReference, String userId,
                               PaymentPurpose purpose, BigDecimal amount, String reason) {
        super(paymentId, "Payment");
        this.paymentReference = paymentReference;
        this.userId = userId;
        this.purpose = purpose;
        this.amount = amount;
        this.reason = reason;
    }

    public String getPaymentReference() { return paymentReference; }
    public String getUserId() { return userId; }
    public PaymentPurpose getPurpose() { return purpose; }
    public BigDecimal getAmount() { return amount; }
    public String getReason() { return reason; }
}
