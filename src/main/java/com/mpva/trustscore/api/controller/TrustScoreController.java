package com.mpva.trustscore.api.controller;

import com.mpva.shared.api.ApiResponse;
import com.mpva.trustscore.application.dto.TrustScoreDtos;
import com.mpva.trustscore.application.service.TrustScoreService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Trust Score", description = "Property trust score calculation and risk classification")
@RestController
@RequestMapping("/api/v1/trust-scores")
@SecurityRequirement(name = "Bearer Authentication")
public class TrustScoreController {

    private final TrustScoreService trustScoreService;

    public TrustScoreController(TrustScoreService trustScoreService) {
        this.trustScoreService = trustScoreService;
    }

    @Operation(summary = "Calculate trust score for a property")
    @PostMapping("/calculate")
    public ResponseEntity<ApiResponse<TrustScoreDtos.TrustScoreResponse>> calculate(
            @Valid @RequestBody TrustScoreDtos.CalculateTrustScoreRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Trust score calculated",
                trustScoreService.calculateAndSave(request)));
    }

    @Operation(summary = "Get trust score by property ID")
    @GetMapping("/property/{propertyId}")
    public ResponseEntity<ApiResponse<TrustScoreDtos.TrustScoreResponse>> getByProperty(
            @PathVariable String propertyId) {
        return ResponseEntity.ok(ApiResponse.success(trustScoreService.findByPropertyId(propertyId)));
    }

    @Operation(summary = "Get trust score by verification ID")
    @GetMapping("/verification/{verificationId}")
    public ResponseEntity<ApiResponse<TrustScoreDtos.TrustScoreResponse>> getByVerification(
            @PathVariable String verificationId) {
        return ResponseEntity.ok(ApiResponse.success(trustScoreService.findByVerificationId(verificationId)));
    }
}
