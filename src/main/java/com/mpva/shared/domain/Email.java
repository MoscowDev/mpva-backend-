package com.mpva.shared.domain;

import com.mpva.shared.exception.BusinessRuleViolationException;

import java.util.regex.Pattern;

public final class Email extends ValueObject {

    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[a-zA-Z0-9._%+\\-]+@[a-zA-Z0-9.\\-]+\\.[a-zA-Z]{2,}$");

    private final String value;

    private Email(String value) {
        if (value == null || value.isBlank()) {
            throw new BusinessRuleViolationException("Email cannot be empty");
        }
        String lowercased = value.trim().toLowerCase();
        if (!EMAIL_PATTERN.matcher(lowercased).matches()) {
            throw new BusinessRuleViolationException("Invalid email format: " + value);
        }
        this.value = lowercased;
    }

    public static Email of(String value) {
        return new Email(value);
    }

    public String getValue() {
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
