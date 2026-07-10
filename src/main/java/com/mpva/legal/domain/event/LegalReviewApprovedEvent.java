package com.mpva.legal.domain.event;

import com.mpva.shared.domain.DomainEvent;

public class LegalReviewApprovedEvent extends DomainEvent {
    private final String verificationId;
    private final String propertyId;

    public LegalReviewApprovedEvent(String reviewId, String verificationId, String propertyId) {
        super(reviewId, "LegalReview");
        this.verificationId = verificationId;
        this.propertyId = propertyId;
    }

    public String getVerificationId() { return verificationId; }
    public String getPropertyId() { return propertyId; }
}
