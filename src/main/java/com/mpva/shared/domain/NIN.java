package com.mpva.shared.domain;

import com.mpva.shared.exception.BusinessRuleViolationException;

/**
 * National Identification Number (NIN) — Nigeria's 11-digit biometric ID.
 */
public final class NIN extends ValueObject {

    private final String value;

    private NIN(String value) {
        if (value == null || !value.matches("^\\d{11}$")) {
            throw new BusinessRuleViolationException("NIN must be exactly 11 digits");
        }
        this.value = value;
    }

    public static NIN of(String value) {
        return new NIN(value);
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
