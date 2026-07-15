package com.mpva.user.application.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public final class AuthDtos {

    private AuthDtos() {}

    public record RegisterRequest(
            @NotBlank @Email String email,
            @NotBlank @Pattern(regexp = "^(\\+234|0)[789][01]\\d{8}$", message = "Invalid Nigerian phone number")
            String phoneNumber,
            @NotBlank @Size(min = 6, max = 100) String password,
            @NotBlank @Size(max = 100) String firstName,
            @NotBlank @Size(max = 100) String lastName,
            String accountType
    ) {}

    public record LoginRequest(
            @NotBlank @Email String email,
            @NotBlank String password
    ) {}

    public record RefreshTokenRequest(
            @NotBlank String refreshToken
    ) {}

    public record ChangePasswordRequest(
            @NotBlank String currentPassword,
            @NotBlank @Size(min = 6, max = 100) String newPassword
    ) {}

    public record ForgotPasswordRequest(
            @NotBlank @Email String email
    ) {}

    public record ResetPasswordRequest(
            @NotBlank String token,
            @NotBlank @Size(min = 6, max = 100) String newPassword
    ) {}

    public record TokenResponse(
            String accessToken,
            String refreshToken,
            long expiresIn,
            long refreshExpiresIn,
            String tokenType,
            UserResponse user
    ) {
        public static TokenResponse of(String accessToken, String refreshToken, long expiresIn, long refreshExpiresIn, UserResponse user) {
            return new TokenResponse(accessToken, refreshToken, expiresIn, refreshExpiresIn, "Bearer", user);
        }
    }
}
