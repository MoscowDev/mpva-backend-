package com.mpva.insurance.domain.aggregate;

public enum PolicyStatus {
    QUOTE_GENERATED,
    PENDING_PAYMENT,
    ACTIVE,
    EXPIRED,
    CANCELLED,
    CLAIMED
}
