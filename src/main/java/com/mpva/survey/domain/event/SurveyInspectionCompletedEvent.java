package com.mpva.survey.domain.event;

import com.mpva.shared.domain.DomainEvent;

public class SurveyInspectionCompletedEvent extends DomainEvent {
    private final String verificationId;
    private final String propertyId;
    private final boolean boundaryVerified;

    public SurveyInspectionCompletedEvent(String surveyId, String verificationId,
                                           String propertyId, boolean boundaryVerified) {
        super(surveyId, "SurveyInspection");
        this.verificationId = verificationId;
        this.propertyId = propertyId;
        this.boundaryVerified = boundaryVerified;
    }

    public String getVerificationId() { return verificationId; }
    public String getPropertyId() { return propertyId; }
    public boolean isBoundaryVerified() { return boundaryVerified; }
}
