package com.mpva.registry.application.dto;

import com.mpva.registry.domain.aggregate.RegistryCheckStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.Instant;

public final class RegistryDtos {

    private RegistryDtos() {}

    public record CreateRegistryCheckRequest(
            @NotBlank String propertyId,
            @NotBlank String verificationId,
            @NotBlank String officerId
    ) {}

    public record CompleteRegistryCheckRequest(
            @NotBlank String registryName,
            String registryReference,
            String registeredOwnerName,
            boolean registeredOwnerMatches,
            boolean plotNumberVerified,
            boolean hasGovernmentAcquisition,
            @NotNull RegistryCheckStatus outcome,
            String discrepancyNotes
    ) {}

    public record RegistryCheckResponse(
            String id,
            String propertyId,
            String verificationId,
            String officerId,
            RegistryCheckStatus status,
            String registryName,
            String registryReference,
            String registeredOwnerName,
            boolean registeredOwnerMatches,
            boolean plotNumberVerified,
            boolean hasGovernmentAcquisition,
            String discrepancyNotes,
            Instant completedAt,
            Instant createdAt
    ) {}
}
