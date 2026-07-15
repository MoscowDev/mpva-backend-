package com.mpva.user.application.dto;

import com.mpva.user.domain.aggregate.UserStatus;
import com.mpva.security.Role;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Set;

public record UserResponse(
        String id,
        String email,
        String name,
        String phoneNumber,
        UserStatus status,
        Set<Role> roles,
        com.mpva.user.domain.aggregate.ProfileType profileType,
        String firstName,
        String lastName,
        String fullName,
        LocalDate dateOfBirth,
        String gender,
        boolean emailVerified,
        boolean phoneVerified,
        Instant lastLoginAt,
        Instant createdAt
) {}
