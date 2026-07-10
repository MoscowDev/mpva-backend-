package com.mpva.reports.application;

import com.mpva.reports.domain.GeneratedReport;
import com.mpva.reports.domain.ReportType;
import com.mpva.reports.infrastructure.GeneratedReportRepository;
import com.mpva.reports.infrastructure.QrCodeService;
import com.mpva.shared.exception.ResourceNotFoundException;
import com.mpva.shared.storage.StorageService;
import com.mpva.shared.storage.StoredFile;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.ByteArrayInputStream;
import java.time.Instant;
import java.util.Map;

@Slf4j
@Service
@Transactional
public class ReportService {

    private final ReportGenerator reportGenerator;
    private final QrCodeService qrCodeService;
    private final StorageService storageService;
    private final GeneratedReportRepository reportRepository;

    @Value("${mpva.reports.base-url:http://localhost:8080}")
    private String baseUrl;

    public ReportService(ReportGenerator reportGenerator, QrCodeService qrCodeService,
                          StorageService storageService, GeneratedReportRepository reportRepository) {
        this.reportGenerator = reportGenerator;
        this.qrCodeService = qrCodeService;
        this.storageService = storageService;
        this.reportRepository = reportRepository;
    }

    @PreAuthorize("hasAuthority('PERMISSION_REPORT_GENERATE')")
    public GeneratedReport generateVerificationReport(String propertyId, String verificationId,
                                                       String ownerId, Map<String, Object> reportData) {
        return generateAndStore(propertyId, ownerId, ReportType.VERIFICATION_REPORT,
                "verification_report", "verification-report-" + propertyId + ".pdf", reportData);
    }

    @PreAuthorize("hasAuthority('PERMISSION_REPORT_GENERATE')")
    public GeneratedReport generateTrustCertificate(String propertyId, String ownerId,
                                                      Map<String, Object> reportData) {
        return generateAndStore(propertyId, ownerId, ReportType.TRUST_CERTIFICATE,
                "trust_certificate", "trust-certificate-" + propertyId + ".pdf", reportData);
    }

    @PreAuthorize("hasAuthority('PERMISSION_INSURANCE_CERTIFICATES')")
    public GeneratedReport generateInsuranceCertificate(String policyId, String ownerId,
                                                          Map<String, Object> reportData) {
        return generateAndStore(policyId, ownerId, ReportType.INSURANCE_CERTIFICATE,
                "insurance_certificate", "insurance-cert-" + policyId + ".pdf", reportData);
    }

    @Transactional(readOnly = true)
    @PreAuthorize("hasAuthority('PERMISSION_REPORT_VIEW')")
    public GeneratedReport findById(String reportId) {
        return reportRepository.findById(reportId)
                .orElseThrow(() -> new ResourceNotFoundException("Report", reportId));
    }

    @Transactional(readOnly = true)
    @PreAuthorize("hasAuthority('PERMISSION_REPORT_DOWNLOAD')")
    public String getDownloadUrl(String reportId) {
        GeneratedReport report = findById(reportId);
        return storageService.generatePresignedUrl(report.getFileKey(), 3600);
    }

    private GeneratedReport generateAndStore(String entityId, String ownerId, ReportType type,
                                              String template, String fileName, Map<String, Object> data) {
        // Generate PDF bytes
        byte[] pdfBytes = reportGenerator.generate(template, data);

        // Generate QR code pointing to report verification URL
        String verificationUrl = baseUrl + "/api/v1/reports/verify/" + entityId;
        byte[] qrBytes = qrCodeService.generateQrCode(verificationUrl);

        // Store PDF
        StoredFile stored = storageService.store(
                new ByteArrayInputStream(pdfBytes), fileName, "application/pdf", "reports");

        // Store QR code
        StoredFile qrStored = storageService.store(
                new ByteArrayInputStream(qrBytes), fileName.replace(".pdf", "-qr.png"),
                "image/png", "reports/qrcodes");

        GeneratedReport report = GeneratedReport.of(entityId, ownerId, type, stored.fileKey(), fileName);
        report.setQrCodeUrl(qrStored.fileKey());

        log.info("[REPORTS] Generated {} for entity {}", type, entityId);
        return reportRepository.save(report);
    }
}
