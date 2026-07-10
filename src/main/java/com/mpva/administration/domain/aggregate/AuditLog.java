package com.mpva.administration.domain.aggregate;

import com.mpva.shared.domain.BaseEntity;
import jakarta.persistence.*;
import lombok.Getter;

import java.time.Instant;

@Getter
@Entity
@Table(name = "audit_logs", indexes = {
        @Index(name = "idx_audit_actor_id", columnList = "actor_id"),
        @Index(name = "idx_audit_action", columnList = "action"),
        @Index(name = "idx_audit_resource", columnList = "resource"),
        @Index(name = "idx_audit_created_at", columnList = "created_at")
})
public class AuditLog extends BaseEntity {

    @Column(name = "actor_id", length = 36)
    private String actorId;

    @Column(name = "actor_email", length = 150)
    private String actorEmail;

    @Column(name = "action", nullable = false, length = 100)
    private String action;

    @Column(name = "resource", nullable = false, length = 100)
    private String resource;

    @Column(name = "resource_id", length = 36)
    private String resourceId;

    @Column(name = "details", columnDefinition = "TEXT")
    private String details;

    @Column(name = "ip_address", length = 45)
    private String ipAddress;

    @Column(name = "timestamp", nullable = false)
    private Instant timestamp;

    protected AuditLog() {}

    public static AuditLog record(String actorId, String actorEmail, String action,
                                  String resource, String resourceId, String details, String ipAddress) {
        AuditLog log = new AuditLog();
        log.actorId = actorId;
        log.actorEmail = actorEmail;
        log.action = action;
        log.resource = resource;
        log.resourceId = resourceId;
        log.details = details;
        log.ipAddress = ipAddress;
        log.timestamp = Instant.now();
        return log;
    }
}
