package com.mpva.legal.domain.event;

import com.mpva.shared.domain.DomainEvent;

public class LegalReviewRejectedEvent extends DomainEvent {
    private final String verificationId;
    private final String propertyId;
    private final String reason;

    public LegalReviewRejectedEvent(String reviewId, String verificationId, String propertyId, String reason) {
        super(reviewId, "LegalReview");
        this.verificationId = verificationId;
        this.propertyId = propertyId;
        this.reason = reason;
    }

    public String getVerificationId() { return verificationId; }
    public String getPropertyId() { return propertyId; }
    public String getReason() { return reason; }
}
