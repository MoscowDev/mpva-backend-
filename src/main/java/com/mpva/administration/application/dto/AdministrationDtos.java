package com.mpva.administration.application.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Map;

public class AdministrationDtos {

    public record DashboardStats(
            long totalUsers,
            long totalProperties,
            long verifiedProperties,
            long pendingVerifications,
            long activePolicies,
            long pendingClaims,
            BigDecimal totalPremiumsCollected,
            Map<String, Long> userCountByRole,
            Map<String, Long> propertyCountByStatus
    ) {}

    public record AuditLogResponse(
            String id,
            String actorId,
            String actorEmail,
            String action,
            String resource,
            String resourceId,
            String details,
            String ipAddress,
            Instant timestamp
    ) {}

    public record PlatformConfigResponse(
            String id,
            String configKey,
            String configValue,
            String description,
            String category
    ) {}

    public record UpdateConfigRequest(
            String value
    ) {}
}
