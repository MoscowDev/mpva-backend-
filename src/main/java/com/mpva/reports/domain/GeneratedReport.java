package com.mpva.reports.domain;

import com.mpva.shared.domain.BaseEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;

@Getter
@Setter
@Entity
@Table(name = "generated_reports", indexes = {
        @Index(name = "idx_gr_entity_id", columnList = "entity_id"),
        @Index(name = "idx_gr_type", columnList = "report_type"),
        @Index(name = "idx_gr_owner_id", columnList = "owner_id")
})
public class GeneratedReport extends BaseEntity {

    @Column(name = "entity_id", nullable = false, length = 36)
    private String entityId;

    @Column(name = "owner_id", nullable = false, length = 36)
    private String ownerId;

    @Enumerated(EnumType.STRING)
    @Column(name = "report_type", nullable = false, length = 30)
    private ReportType reportType;

    @Column(name = "file_key", nullable = false, length = 500)
    private String fileKey;

    @Column(name = "file_name", nullable = false, length = 255)
    private String fileName;

    @Column(name = "qr_code_url", length = 500)
    private String qrCodeUrl;

    @Column(name = "generated_at", nullable = false)
    private Instant generatedAt;

    @Column(name = "expires_at")
    private Instant expiresAt;

    public static GeneratedReport of(String entityId, String ownerId, ReportType type,
                                      String fileKey, String fileName) {
        GeneratedReport report = new GeneratedReport();
        report.entityId = entityId;
        report.ownerId = ownerId;
        report.reportType = type;
        report.fileKey = fileKey;
        report.fileName = fileName;
        report.generatedAt = Instant.now();
        report.expiresAt = Instant.now().plusSeconds(86400 * 365L); // 1 year
        return report;
    }
}
