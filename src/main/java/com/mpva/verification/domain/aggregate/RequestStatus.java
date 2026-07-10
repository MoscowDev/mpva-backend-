package com.mpva.verification.domain.aggregate;

public enum RequestStatus {
    PENDING,
    ASSIGNED,
    IN_PROGRESS,
    SURVEY_COMPLETED,
    LEGAL_REVIEW_COMPLETED,
    REGISTRY_CHECK_COMPLETED,
    COMPLETED,
    FAILED,
    ESCALATED,
    CANCELLED
}
