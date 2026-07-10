package com.mpva.survey.domain.aggregate;

import com.mpva.shared.domain.AggregateRoot;
import com.mpva.shared.exception.BusinessRuleViolationException;
import com.mpva.survey.domain.event.SurveyInspectionCompletedEvent;
import jakarta.persistence.*;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

@Getter
@Entity
@Table(name = "survey_inspections", indexes = {
        @Index(name = "idx_si_property_id", columnList = "property_id"),
        @Index(name = "idx_si_verification_id", columnList = "verification_id"),
        @Index(name = "idx_si_surveyor_id", columnList = "surveyor_id"),
        @Index(name = "idx_si_status", columnList = "status")
})
public class SurveyInspection extends AggregateRoot {

    @Column(name = "property_id", nullable = false, length = 36)
    private String propertyId;

    @Column(name = "verification_id", nullable = false, length = 36)
    private String verificationId;

    @Column(name = "surveyor_id", nullable = false, length = 36)
    private String surveyorId;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private SurveyStatus status;

    @Column(name = "scheduled_date")
    private LocalDate scheduledDate;

    @Column(name = "inspection_date")
    private LocalDate inspectionDate;

    @Column(name = "gps_latitude", precision = 10, scale = 7)
    private BigDecimal latitude;

    @Column(name = "gps_longitude", precision = 10, scale = 7)
    private BigDecimal longitude;

    @Column(name = "gps_accuracy_meters", precision = 6, scale = 2)
    private BigDecimal gpsAccuracyMeters;

    @Column(name = "boundary_verified", nullable = false)
    private boolean boundaryVerified = false;

    @Column(name = "actual_area_sqm", precision = 12, scale = 4)
    private BigDecimal actualAreaSqm;

    @Column(name = "survey_plan_number", length = 100)
    private String surveyPlanNumber;

    @Column(name = "inspection_findings", columnDefinition = "TEXT")
    private String inspectionFindings;

    @Column(name = "recommendations", columnDefinition = "TEXT")
    private String recommendations;

    @Column(name = "photo_count", nullable = false)
    private int photoCount = 0;

    @Column(name = "completed_at")
    private Instant completedAt;

    protected SurveyInspection() {}

    public static SurveyInspection create(String propertyId, String verificationId,
                                           String surveyorId, LocalDate scheduledDate) {
        SurveyInspection si = new SurveyInspection();
        si.propertyId = propertyId;
        si.verificationId = verificationId;
        si.surveyorId = surveyorId;
        si.scheduledDate = scheduledDate;
        si.status = SurveyStatus.SCHEDULED;
        return si;
    }

    public void start() {
        if (status != SurveyStatus.SCHEDULED) throw new BusinessRuleViolationException("Survey must be SCHEDULED to start");
        this.status = SurveyStatus.IN_PROGRESS;
        this.inspectionDate = LocalDate.now();
    }

    public void complete(BigDecimal latitude, BigDecimal longitude, BigDecimal accuracy,
                          boolean boundaryVerified, BigDecimal actualAreaSqm,
                          String surveyPlanNumber, String findings, String recommendations, int photoCount) {
        if (status != SurveyStatus.IN_PROGRESS) throw new BusinessRuleViolationException("Survey must be IN_PROGRESS to complete");
        this.latitude = latitude;
        this.longitude = longitude;
        this.gpsAccuracyMeters = accuracy;
        this.boundaryVerified = boundaryVerified;
        this.actualAreaSqm = actualAreaSqm;
        this.surveyPlanNumber = surveyPlanNumber;
        this.inspectionFindings = findings;
        this.recommendations = recommendations;
        this.photoCount = photoCount;
        this.completedAt = Instant.now();
        this.status = SurveyStatus.COMPLETED;

        registerEvent(new SurveyInspectionCompletedEvent(getId(), verificationId, propertyId, boundaryVerified));
    }

    public void cancel(String reason) {
        this.status = SurveyStatus.CANCELLED;
    }
}
