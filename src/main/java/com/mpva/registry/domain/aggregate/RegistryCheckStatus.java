package com.mpva.registry.domain.aggregate;

public enum RegistryCheckStatus {
    PENDING,
    IN_PROGRESS,
    VERIFIED,
    NOT_FOUND,
    DISCREPANCY,
    MANUAL_REVIEW_REQUIRED,
    COMPLETED
}
