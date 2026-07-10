package com.mpva.shared.domain;

import com.mpva.shared.exception.BusinessRuleViolationException;

import java.util.regex.Pattern;

public final class PhoneNumber extends ValueObject {

    private static final Pattern NIGERIAN_PHONE = Pattern.compile("^(\\+234|0)[789][01]\\d{8}$");

    private final String value;

    private PhoneNumber(String value) {
        String normalised = normalise(value);
        if (!NIGERIAN_PHONE.matcher(normalised).matches()) {
            throw new BusinessRuleViolationException("Invalid Nigerian phone number: " + value);
        }
        this.value = normalised;
    }

    public static PhoneNumber of(String value) {
        return new PhoneNumber(value);
    }

    private static String normalise(String phone) {
        if (phone == null) throw new BusinessRuleViolationException("Phone number cannot be null");
        return phone.trim().replaceAll("\\s+", "");
    }

    public String getValue() {
        return value;
    }

    public String toInternationalFormat() {
        if (value.startsWith("0")) {
            return "+234" + value.substring(1);
        }
        return value;
    }

    @Override
    protected Object[] getEqualityComponents() {
        return new Object[]{value};
    }

    @Override
    public String toString() {
        return value;
    }
}
