package com.mpva.survey.mapper;

import com.mpva.survey.application.dto.SurveyDtos;
import com.mpva.survey.domain.aggregate.SurveyInspection;
import com.mpva.survey.domain.aggregate.SurveyStatus;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-07-03T22:41:43+0100",
    comments = "version: 1.5.5.Final, compiler: javac, environment: Java 24.0.2 (Oracle Corporation)"
)
@Component
public class SurveyMapperImpl implements SurveyMapper {

    @Override
    public SurveyDtos.SurveyResponse toResponse(SurveyInspection inspection) {
        if ( inspection == null ) {
            return null;
        }

        String id = null;
        String propertyId = null;
        String verificationId = null;
        String surveyorId = null;
        SurveyStatus status = null;
        LocalDate scheduledDate = null;
        LocalDate inspectionDate = null;
        BigDecimal latitude = null;
        BigDecimal longitude = null;
        boolean boundaryVerified = false;
        BigDecimal actualAreaSqm = null;
        String surveyPlanNumber = null;
        String inspectionFindings = null;
        String recommendations = null;
        int photoCount = 0;
        Instant completedAt = null;
        Instant createdAt = null;

        id = inspection.getId();
        propertyId = inspection.getPropertyId();
        verificationId = inspection.getVerificationId();
        surveyorId = inspection.getSurveyorId();
        status = inspection.getStatus();
        scheduledDate = inspection.getScheduledDate();
        inspectionDate = inspection.getInspectionDate();
        latitude = inspection.getLatitude();
        longitude = inspection.getLongitude();
        boundaryVerified = inspection.isBoundaryVerified();
        actualAreaSqm = inspection.getActualAreaSqm();
        surveyPlanNumber = inspection.getSurveyPlanNumber();
        inspectionFindings = inspection.getInspectionFindings();
        recommendations = inspection.getRecommendations();
        photoCount = inspection.getPhotoCount();
        completedAt = inspection.getCompletedAt();
        createdAt = inspection.getCreatedAt();

        SurveyDtos.SurveyResponse surveyResponse = new SurveyDtos.SurveyResponse( id, propertyId, verificationId, surveyorId, status, scheduledDate, inspectionDate, latitude, longitude, boundaryVerified, actualAreaSqm, surveyPlanNumber, inspectionFindings, recommendations, photoCount, completedAt, createdAt );

        return surveyResponse;
    }
}
