package com.mpva.shared.domain;

import com.mpva.shared.exception.BusinessRuleViolationException;

/**
 * Bank Verification Number (BVN) — Nigeria's 11-digit banking identity number.
 */
public final class BVN extends ValueObject {

    private final String value;

    private BVN(String value) {
        if (value == null || !value.matches("^\\d{11}$")) {
            throw new BusinessRuleViolationException("BVN must be exactly 11 digits");
        }
        this.value = value;
    }

    public static BVN of(String value) {
        return new BVN(value);
    }

    public String getValue() {
        return value;
    }

    public String getMasked() {
        return "****" + value.substring(7);
    }

    @Override
    protected Object[] getEqualityComponents() {
        return new Object[]{value};
    }

    @Override
    public String toString() {
        return getMasked();
    }
}
