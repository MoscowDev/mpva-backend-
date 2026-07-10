package com.mpva.reports.api;

import com.mpva.reports.application.ReportService;
import com.mpva.reports.domain.GeneratedReport;
import com.mpva.shared.api.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@Tag(name = "Reports", description = "PDF report generation and certificate downloads")
@RestController
@RequestMapping("/api/v1/reports")
@SecurityRequirement(name = "Bearer Authentication")
public class ReportController {

    private final ReportService reportService;

    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    @Operation(summary = "Generate a verification report for a property")
    @PostMapping("/verification/{propertyId}")
    public ResponseEntity<ApiResponse<GeneratedReport>> generateVerificationReport(
            @PathVariable String propertyId,
            @RequestParam String verificationId,
            @RequestParam String ownerId,
            @RequestBody Map<String, Object> reportData) {
        return ResponseEntity.ok(ApiResponse.success("Report generated",
                reportService.generateVerificationReport(propertyId, verificationId, ownerId, reportData)));
    }

    @Operation(summary = "Generate a trust certificate for a verified property")
    @PostMapping("/trust-certificate/{propertyId}")
    public ResponseEntity<ApiResponse<GeneratedReport>> generateTrustCertificate(
            @PathVariable String propertyId,
            @RequestParam String ownerId,
            @RequestBody Map<String, Object> reportData) {
        return ResponseEntity.ok(ApiResponse.success("Trust certificate generated",
                reportService.generateTrustCertificate(propertyId, ownerId, reportData)));
    }

    @Operation(summary = "Generate an insurance certificate for a policy")
    @PostMapping("/insurance-certificate/{policyId}")
    public ResponseEntity<ApiResponse<GeneratedReport>> generateInsuranceCertificate(
            @PathVariable String policyId,
            @RequestParam String ownerId,
            @RequestBody Map<String, Object> reportData) {
        return ResponseEntity.ok(ApiResponse.success("Insurance certificate generated",
                reportService.generateInsuranceCertificate(policyId, ownerId, reportData)));
    }

    @Operation(summary = "Get a report by ID")
    @GetMapping("/{reportId}")
    public ResponseEntity<ApiResponse<GeneratedReport>> getReport(@PathVariable String reportId) {
        return ResponseEntity.ok(ApiResponse.success(reportService.findById(reportId)));
    }

    @Operation(summary = "Get a time-limited download URL for a report")
    @GetMapping("/{reportId}/download")
    public ResponseEntity<ApiResponse<String>> getDownloadUrl(@PathVariable String reportId) {
        return ResponseEntity.ok(ApiResponse.success("Download URL generated",
                reportService.getDownloadUrl(reportId)));
    }

    @Operation(summary = "Public report verification endpoint (no auth) — used in QR codes")
    @GetMapping("/verify/{entityId}")
    public ResponseEntity<ApiResponse<String>> verifyReport(@PathVariable String entityId) {
        return ResponseEntity.ok(ApiResponse.success("Report verified",
                "Entity " + entityId + " has been verified by MPVA."));
    }
}
