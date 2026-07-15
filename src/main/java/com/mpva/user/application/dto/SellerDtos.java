package com.mpva.user.application.dto;

import com.mpva.user.domain.aggregate.UserStatus;
import com.mpva.user.domain.aggregate.ProfileType;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public final class SellerDtos {

    private SellerDtos() {}

    public record CreateSellerRequest() {}

    public record SellerResponse(
            String id,
            String email,
            String name,
            UserStatus status,
            ProfileType role
    ) {}
}
