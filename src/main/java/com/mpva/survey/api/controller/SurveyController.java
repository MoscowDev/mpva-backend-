package com.mpva.survey.api.controller;

import com.mpva.shared.api.ApiResponse;
import com.mpva.survey.application.dto.SurveyDtos;
import com.mpva.survey.application.service.SurveyService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Survey", description = "Property site inspection and survey management")
@RestController
@RequestMapping("/api/v1/surveys")
@SecurityRequirement(name = "Bearer Authentication")
public class SurveyController {

    private final SurveyService surveyService;

    public SurveyController(SurveyService surveyService) {
        this.surveyService = surveyService;
    }

    @Operation(summary = "Schedule a survey inspection")
    @PreAuthorize("hasAuthority('PERMISSION_SURVEY_CONDUCT') or hasAuthority('PERMISSION_VERIFICATION_ASSIGN')")
    @PostMapping
    public ResponseEntity<ApiResponse<SurveyDtos.SurveyResponse>> createSurvey(
            @Valid @RequestBody SurveyDtos.CreateSurveyRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.created(surveyService.createSurvey(request)));
    }

    @Operation(summary = "Get survey for a verification")
    @PreAuthorize("hasAuthority('PERMISSION_PROPERTY_READ')")
    @GetMapping("/verification/{verificationId}")
    public ResponseEntity<ApiResponse<SurveyDtos.SurveyResponse>> getByVerification(
            @PathVariable String verificationId) {
        return ResponseEntity.ok(ApiResponse.success(surveyService.findByVerificationId(verificationId)));
    }

    @Operation(summary = "Start a survey inspection")
    @PreAuthorize("hasAuthority('PERMISSION_SURVEY_CONDUCT')")
    @PostMapping("/{id}/start")
    public ResponseEntity<ApiResponse<SurveyDtos.SurveyResponse>> startSurvey(@PathVariable String id) {
        return ResponseEntity.ok(ApiResponse.success("Survey started", surveyService.startSurvey(id)));
    }

    @Operation(summary = "Complete a survey inspection with findings")
    @PreAuthorize("hasAuthority('PERMISSION_SURVEY_CONDUCT')")
    @PostMapping("/{id}/complete")
    public ResponseEntity<ApiResponse<SurveyDtos.SurveyResponse>> completeSurvey(
            @PathVariable String id,
            @Valid @RequestBody SurveyDtos.CompleteSurveyRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Survey completed", surveyService.completeSurvey(id, request)));
    }
}
