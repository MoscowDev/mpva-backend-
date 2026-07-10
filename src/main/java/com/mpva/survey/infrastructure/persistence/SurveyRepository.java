package com.mpva.survey.infrastructure.persistence;

import com.mpva.survey.domain.aggregate.SurveyInspection;
import com.mpva.survey.domain.aggregate.SurveyStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface SurveyRepository extends JpaRepository<SurveyInspection, String> {

    Optional<SurveyInspection> findByVerificationIdAndDeletedFalse(String verificationId);

    Page<SurveyInspection> findAllBySurveyorIdAndDeletedFalse(String surveyorId, Pageable pageable);

    Page<SurveyInspection> findAllByStatusAndDeletedFalse(SurveyStatus status, Pageable pageable);
}
