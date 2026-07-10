package com.mpva.survey.application.service;

import com.mpva.shared.domain.DomainEventPublisher;
import com.mpva.shared.exception.ResourceNotFoundException;
import com.mpva.survey.application.dto.SurveyDtos;
import com.mpva.survey.domain.aggregate.SurveyInspection;
import com.mpva.survey.infrastructure.persistence.SurveyRepository;
import com.mpva.survey.mapper.SurveyMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@Transactional
public class SurveyService {

    private final SurveyRepository surveyRepository;
    private final SurveyMapper surveyMapper;
    private final DomainEventPublisher eventPublisher;

    public SurveyService(SurveyRepository surveyRepository, SurveyMapper surveyMapper,
                          DomainEventPublisher eventPublisher) {
        this.surveyRepository = surveyRepository;
        this.surveyMapper = surveyMapper;
        this.eventPublisher = eventPublisher;
    }

    @PreAuthorize("hasAuthority('PERMISSION_VERIFICATION_ASSIGN')")
    public SurveyDtos.SurveyResponse createSurvey(SurveyDtos.CreateSurveyRequest request) {
        SurveyInspection inspection = SurveyInspection.create(
                request.propertyId(), request.verificationId(),
                request.surveyorId(), request.scheduledDate()
        );
        return surveyMapper.toResponse(surveyRepository.save(inspection));
    }

    @Transactional(readOnly = true)
    public SurveyDtos.SurveyResponse findByVerificationId(String verificationId) {
        return surveyMapper.toResponse(
                surveyRepository.findByVerificationIdAndDeletedFalse(verificationId)
                        .orElseThrow(() -> new ResourceNotFoundException("Survey for verification", verificationId))
        );
    }

    @PreAuthorize("hasAuthority('PERMISSION_SURVEY_CONDUCT')")
    public SurveyDtos.SurveyResponse startSurvey(String surveyId) {
        SurveyInspection inspection = getSurvey(surveyId);
        inspection.start();
        return surveyMapper.toResponse(surveyRepository.save(inspection));
    }

    @PreAuthorize("hasAuthority('PERMISSION_SURVEY_CONDUCT')")
    public SurveyDtos.SurveyResponse completeSurvey(String surveyId, SurveyDtos.CompleteSurveyRequest request) {
        SurveyInspection inspection = getSurvey(surveyId);
        inspection.complete(
                request.latitude(), request.longitude(), request.gpsAccuracyMeters(),
                request.boundaryVerified(), request.actualAreaSqm(), request.surveyPlanNumber(),
                request.inspectionFindings(), request.recommendations(), request.photoCount()
        );
        SurveyInspection saved = surveyRepository.save(inspection);
        eventPublisher.publishAll(saved);
        return surveyMapper.toResponse(saved);
    }

    private SurveyInspection getSurvey(String id) {
        return surveyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("SurveyInspection", id));
    }
}
