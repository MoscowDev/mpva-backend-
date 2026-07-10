package com.mpva.administration.infrastructure.persistence;

import com.mpva.administration.domain.aggregate.AuditLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface AuditLogRepository extends JpaRepository<AuditLog, String> {

    Page<AuditLog> findAllByActorEmailContainingIgnoreCaseOrderByTimestampDesc(String actorEmail, Pageable pageable);

    @Query("""
            SELECT a FROM AuditLog a
            WHERE (:actorEmail IS NULL OR a.actorEmail LIKE %:actorEmail%)
            AND (:action IS NULL OR a.action = :action)
            AND (:resource IS NULL OR a.resource = :resource)
            """)
    Page<AuditLog> searchLogs(
            @Param("actorEmail") String actorEmail,
            @Param("action") String action,
            @Param("resource") String resource,
            Pageable pageable);
}
