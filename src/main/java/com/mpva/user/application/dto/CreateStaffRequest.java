package com.mpva.user.application.dto;

import com.mpva.security.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CreateStaffRequest(
        @NotBlank @Email String email,
        @NotBlank @Pattern(regexp = "^(\\+234|0)[789][01]\\d{8}$", message = "Invalid Nigerian phone number")
        String phoneNumber,
        @NotBlank @Size(max = 100) String firstName,
        @NotBlank @Size(max = 100) String lastName,
        @NotBlank @Size(min = 6, max = 100) String password,
        @NotNull Role role
) {}
