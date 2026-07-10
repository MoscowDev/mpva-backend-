package com.mpva.survey.application.dto;

import com.mpva.survey.domain.aggregate.SurveyStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

public final class SurveyDtos {

    private SurveyDtos() {}

    public record CreateSurveyRequest(
            @NotBlank String propertyId,
            @NotBlank String verificationId,
            @NotBlank String surveyorId,
            @NotNull LocalDate scheduledDate
    ) {}

    public record CompleteSurveyRequest(
            @NotNull BigDecimal latitude,
            @NotNull BigDecimal longitude,
            BigDecimal gpsAccuracyMeters,
            boolean boundaryVerified,
            BigDecimal actualAreaSqm,
            String surveyPlanNumber,
            @NotBlank String inspectionFindings,
            String recommendations,
            int photoCount
    ) {}

    public record SurveyResponse(
            String id,
            String propertyId,
            String verificationId,
            String surveyorId,
            SurveyStatus status,
            LocalDate scheduledDate,
            LocalDate inspectionDate,
            BigDecimal latitude,
            BigDecimal longitude,
            boolean boundaryVerified,
            BigDecimal actualAreaSqm,
            String surveyPlanNumber,
            String inspectionFindings,
            String recommendations,
            int photoCount,
            Instant completedAt,
            Instant createdAt
    ) {}
}
