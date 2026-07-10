package com.mpva.user.domain.policy;

import com.mpva.shared.exception.BusinessRuleViolationException;

import java.util.regex.Pattern;

public class PasswordPolicy {

    private static final Pattern HAS_UPPERCASE = Pattern.compile("[A-Z]");
    private static final Pattern HAS_LOWERCASE = Pattern.compile("[a-z]");
    private static final Pattern HAS_DIGIT = Pattern.compile("\\d");
    private static final Pattern HAS_SPECIAL = Pattern.compile("[^a-zA-Z0-9]");
    private static final int MIN_LENGTH = 8;

    public void validate(String password) {
        if (password == null || password.length() < MIN_LENGTH) {
            throw new BusinessRuleViolationException("Password must be at least " + MIN_LENGTH + " characters long");
        }
        if (!HAS_UPPERCASE.matcher(password).find()) {
            throw new BusinessRuleViolationException("Password must contain at least one uppercase letter");
        }
        if (!HAS_LOWERCASE.matcher(password).find()) {
            throw new BusinessRuleViolationException("Password must contain at least one lowercase letter");
        }
        if (!HAS_DIGIT.matcher(password).find()) {
            throw new BusinessRuleViolationException("Password must contain at least one digit");
        }
        if (!HAS_SPECIAL.matcher(password).find()) {
            throw new BusinessRuleViolationException("Password must contain at least one special character");
        }
    }
}
