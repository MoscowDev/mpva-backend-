package com.mpva.reports.infrastructure;

import com.mpva.reports.domain.GeneratedReport;
import com.mpva.reports.domain.ReportType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface GeneratedReportRepository extends JpaRepository<GeneratedReport, String> {
    Page<GeneratedReport> findAllByOwnerIdAndDeletedFalse(String ownerId, Pageable pageable);
    List<GeneratedReport> findAllByEntityIdAndReportTypeAndDeletedFalse(String entityId, ReportType type);
    Optional<GeneratedReport> findTopByEntityIdAndReportTypeOrderByGeneratedAtDesc(String entityId, ReportType type);
}
