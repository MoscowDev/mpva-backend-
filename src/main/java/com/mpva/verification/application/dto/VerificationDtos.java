package com.mpva.verification.application.dto;

import com.mpva.verification.domain.aggregate.VerificationPriority;
import com.mpva.verification.domain.aggregate.RequestStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.Instant;
import java.util.List;

public final class VerificationDtos {

    private VerificationDtos() {}

    public record CreateVerificationRequest(
            @NotBlank String propertyId,
            @NotNull VerificationPriority priority
    ) {}

    public record AssignOfficerRequest(
            @NotBlank String officerId,
            @NotBlank String officerName
    ) {}

    public record StepCompletionRequest(
            @NotBlank String notes
    ) {}

    public record OutcomeRequest(
            @NotBlank String notes
    ) {}

    public record EscalationRequest(
            @NotBlank String reason
    ) {}

    public record VerificationResponse(
            String id,
            String reference,
            String propertyId,
            String ownerId,
            String buyerId,
            RequestStatus status,
            Float trustScore,
            VerificationPriority priority,
            String assignedOfficerId,
            Instant assignedAt,
            Instant dueDate,
            Instant completedAt,
            String outcomeNotes,
            String failureReason,
            boolean surveyCompleted,
            boolean legalReviewCompleted,
            boolean registryCheckCompleted,
            int escalationCount,
            List<TimelineEntry> timeline,
            Instant createdAt
    ) {}

    public record TimelineEntry(
            String id,
            String status,
            String actorId,
            String actorName,
            String notes,
            Instant occurredAt
    ) {}
}
