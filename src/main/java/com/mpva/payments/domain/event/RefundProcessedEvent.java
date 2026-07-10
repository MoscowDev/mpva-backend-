package com.mpva.payments.domain.event;

import com.mpva.shared.domain.DomainEvent;
import java.math.BigDecimal;

public class RefundProcessedEvent extends DomainEvent {
    private final String paymentReference;
    private final String userId;
    private final BigDecimal refundAmount;
    private final String reason;

    public RefundProcessedEvent(String paymentId, String paymentReference, String userId,
                                 BigDecimal refundAmount, String reason) {
        super(paymentId, "Payment");
        this.paymentReference = paymentReference;
        this.userId = userId;
        this.refundAmount = refundAmount;
        this.reason = reason;
    }

    public String getPaymentReference() { return paymentReference; }
    public String getUserId() { return userId; }
    public BigDecimal getRefundAmount() { return refundAmount; }
    public String getReason() { return reason; }
}
