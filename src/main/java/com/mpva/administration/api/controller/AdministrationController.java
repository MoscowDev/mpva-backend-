package com.mpva.administration.api.controller;

import com.mpva.administration.application.dto.AdministrationDtos;
import com.mpva.administration.application.service.AdministrationService;
import com.mpva.shared.api.ApiResponse;
import com.mpva.shared.api.PagedResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Administration", description = "Platform management, dashboard metrics, audit logs, and configurations")
@RestController
@RequestMapping("/api/v1/admin")
@SecurityRequirement(name = "Bearer Authentication")
public class AdministrationController {

    private final AdministrationService adminService;

    public AdministrationController(AdministrationService adminService) {
        this.adminService = adminService;
    }

    @Operation(summary = "Get high-level dashboard and metrics summary")
    @GetMapping("/dashboard/stats")
    @PreAuthorize("hasAuthority('PERMISSION_ADMIN_DASHBOARD')")
    public ResponseEntity<ApiResponse<AdministrationDtos.DashboardStats>> getStats() {
        return ResponseEntity.ok(ApiResponse.success(adminService.getDashboardStats()));
    }

    @Operation(summary = "Search platform security and operation audit logs")
    @GetMapping("/audit-logs")
    @PreAuthorize("hasAuthority('PERMISSION_ADMIN_AUDIT_LOGS')")
    public ResponseEntity<ApiResponse<PagedResponse<AdministrationDtos.AuditLogResponse>>> getAuditLogs(
            @RequestParam(required = false) String actorEmail,
            @RequestParam(required = false) String action,
            @RequestParam(required = false) String resource,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        
        PagedResponse<AdministrationDtos.AuditLogResponse> logs = 
                adminService.searchAuditLogs(actorEmail, action, resource, page, size);
        return ResponseEntity.ok(ApiResponse.success(logs));
    }

    @Operation(summary = "Get all dynamic platform parameters and configurations")
    @GetMapping("/configs")
    @PreAuthorize("hasAuthority('PERMISSION_ADMIN_PLATFORM_CONFIG')")
    public ResponseEntity<ApiResponse<List<AdministrationDtos.PlatformConfigResponse>>> getConfigs() {
        return ResponseEntity.ok(ApiResponse.success(adminService.getAllConfigs()));
    }

    @Operation(summary = "Update a dynamic platform parameter or configuration weight")
    @PutMapping("/configs/{key}")
    @PreAuthorize("hasAuthority('PERMISSION_ADMIN_PLATFORM_CONFIG')")
    public ResponseEntity<ApiResponse<AdministrationDtos.PlatformConfigResponse>> updateConfig(
            @PathVariable String key,
            @Valid @RequestBody AdministrationDtos.UpdateConfigRequest request,
            @AuthenticationPrincipal UserDetails principal,
            HttpServletRequest servletRequest) {
        
        String ipAddress = servletRequest.getRemoteAddr();
        // Since we don't have user object directly here, we use principal.getUsername()
        AdministrationDtos.PlatformConfigResponse updated = adminService.updateConfig(
                key, request.value(), principal.getUsername(), principal.getUsername(), ipAddress
        );
        return ResponseEntity.ok(ApiResponse.success("Configuration updated successfully", updated));
    }

    @Operation(summary = "Seed default platform configuration values (admin initialization)")
    @PostMapping("/configs/initialize")
    @PreAuthorize("hasAuthority('PERMISSION_ADMIN_PLATFORM_CONFIG')")
    public ResponseEntity<ApiResponse<Void>> initializeConfigs() {
        adminService.createDefaultConfigsIfMissing();
        return ResponseEntity.ok(ApiResponse.success("Default configurations seeded successfully", null));
    }
}
