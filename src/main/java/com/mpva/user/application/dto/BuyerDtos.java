package com.mpva.user.application.dto;

import com.mpva.user.domain.aggregate.UserStatus;
import com.mpva.user.domain.aggregate.ProfileType;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public final class BuyerDtos {

    private BuyerDtos() {}

    public record CreateBuyerRequest(
            Float budget
    ) {}

    public record BuyerResponse(
            String id,
            String email,
            String name,
            UserStatus status,
            ProfileType role,
            Float budget
    ) {}
}
