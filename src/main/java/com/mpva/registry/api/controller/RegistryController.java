package com.mpva.registry.api.controller;

import com.mpva.registry.application.dto.RegistryDtos;
import com.mpva.registry.application.service.RegistryService;
import com.mpva.shared.api.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Registry", description = "Government registry verification checks")
@RestController
@RequestMapping("/api/v1/registry-checks")
@SecurityRequirement(name = "Bearer Authentication")
public class RegistryController {

    private final RegistryService registryService;

    public RegistryController(RegistryService registryService) {
        this.registryService = registryService;
    }

    @Operation(summary = "Initiate a registry check for a property")
    @PostMapping
    public ResponseEntity<ApiResponse<RegistryDtos.RegistryCheckResponse>> createCheck(
            @Valid @RequestBody RegistryDtos.CreateRegistryCheckRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.created(registryService.createCheck(request)));
    }

    @Operation(summary = "Get registry check by verification ID")
    @GetMapping("/verification/{verificationId}")
    public ResponseEntity<ApiResponse<RegistryDtos.RegistryCheckResponse>> getByVerification(
            @PathVariable String verificationId) {
        return ResponseEntity.ok(ApiResponse.success(registryService.findByVerificationId(verificationId)));
    }

    @Operation(summary = "Start the registry check process")
    @PostMapping("/{id}/start")
    public ResponseEntity<ApiResponse<RegistryDtos.RegistryCheckResponse>> startCheck(@PathVariable String id) {
        return ResponseEntity.ok(ApiResponse.success("Registry check started", registryService.startCheck(id)));
    }

    @Operation(summary = "Submit registry check results")
    @PostMapping("/{id}/complete")
    public ResponseEntity<ApiResponse<RegistryDtos.RegistryCheckResponse>> completeCheck(
            @PathVariable String id,
            @Valid @RequestBody RegistryDtos.CompleteRegistryCheckRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Registry check completed", registryService.completeCheck(id, request)));
    }
}
