package com.mpva.property.application.dto;

import com.mpva.property.domain.aggregate.PropertyStatus;
import com.mpva.property.domain.aggregate.PropertyType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public final class PropertyDtos {

    private PropertyDtos() {}

    public record CreatePropertyRequest(
            @NotBlank @Size(max = 255) String title,
            @Size(max = 2000) String description,
            @NotNull PropertyType propertyType,
            @NotBlank String streetAddress,
            @NotBlank String city,
            String localGovernmentArea,
            @NotBlank String state,
            @NotBlank String country,
            @NotBlank String postalCode,
            @Positive BigDecimal estimatedValue,
            Integer bedrooms,
            Integer bathrooms,
            Integer yearBuilt,
            String ownerId,
            boolean isExternal
    ) {}

    public record UpdatePropertyRequest(
            @Size(max = 255) String title,
            @Size(max = 2000) String description,
            PropertyType propertyType,
            @Positive BigDecimal estimatedValue,
            Integer bedrooms,
            Integer bathrooms,
            Integer yearBuilt
    ) {}

    public record PropertyResponse(
            String id,
            String ownerId,
            String title,
            String description,
            PropertyType propertyType,
            PropertyStatus status,
            String streetAddress,
            String city,
            String localGovernmentArea,
            String state,
            BigDecimal estimatedValue,
            Integer bedrooms,
            Integer bathrooms,
            Integer yearBuilt,
            String verificationReference,
            Integer trustScore,
            List<DocumentResponse> documents,
            Instant createdAt,
            Instant updatedAt,
            boolean isExternal
    ) {}

    public record DocumentResponse(
            String id,
            String documentType,
            String documentName,
            String contentType,
            Long fileSizeBytes,
            boolean verified,
            Instant createdAt
    ) {}

    public record PropertySearchRequest(
            PropertyStatus status,
            PropertyType propertyType,
            String state,
            String ownerId
    ) {}
}
