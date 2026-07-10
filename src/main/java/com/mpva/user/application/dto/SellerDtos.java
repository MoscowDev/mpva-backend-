package com.mpva.user.application.dto;

import com.mpva.user.domain.aggregate.UserStatus;
import com.mpva.user.domain.aggregate.UserRole;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public final class SellerDtos {

    private SellerDtos() {}

    public record CreateSellerRequest(
            @NotBlank @Email String email,
            @NotBlank String name,
            @NotBlank String password
    ) {}

    public record SellerResponse(
            String id,
            String email,
            String name,
            UserStatus status,
            UserRole role
    ) {}
}
