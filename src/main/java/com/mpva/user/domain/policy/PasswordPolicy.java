package com.mpva.user.domain.policy;

import com.mpva.shared.exception.BusinessRuleViolationException;

import java.util.regex.Pattern;

public class PasswordPolicy {

    private static final int MIN_LENGTH = 6;

    public void validate(String password) {
        if (password == null || password.length() < MIN_LENGTH) {
            throw new BusinessRuleViolationException("Password must be at least " + MIN_LENGTH + " characters long");
        }
    }
}
