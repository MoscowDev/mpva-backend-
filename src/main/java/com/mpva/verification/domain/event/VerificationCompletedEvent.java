package com.mpva.verification.domain.event;

import com.mpva.shared.domain.DomainEvent;

public class VerificationCompletedEvent extends DomainEvent {
    private final String status;
    private final Float trustScore;

    public VerificationCompletedEvent(String requestId, String status, Float trustScore) {
        super(requestId, "VerificationRequest");
        this.status = status;
        this.trustScore = trustScore;
    }

    public String getStatus() { return status; }
    public Float getTrustScore() { return trustScore; }
}
