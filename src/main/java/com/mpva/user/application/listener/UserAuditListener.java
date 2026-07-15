package com.mpva.user.application.listener;

import com.mpva.administration.domain.aggregate.AuditLog;
import com.mpva.administration.infrastructure.persistence.AuditLogRepository;
import com.mpva.user.domain.event.UserLockedEvent;
import com.mpva.user.domain.event.UserRegisteredEvent;
import com.mpva.user.domain.event.UserRoleChangedEvent;
import com.mpva.user.domain.event.UserStatusChangedEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class UserAuditListener {

    private final AuditLogRepository auditLogRepository;

    public UserAuditListener(AuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
    }

    @Async
    @EventListener
    public void handleUserRegistered(UserRegisteredEvent event) {
        log.info("Audit: User registered: {}", event.getEmail());
        saveLog("SYSTEM", "system@mpva.ng", "USER_REGISTERED", "User", event.getAggregateId(),
                "User registered with email: " + event.getEmail());
    }

    @Async
    @EventListener
    public void handleUserRoleChanged(UserRoleChangedEvent event) {
        log.info("Audit: User role changed: {} - {}", event.getAggregateId(), event.getRole());
        String action = event.isAssigned() ? "ROLE_ASSIGNED" : "ROLE_REMOVED";
        saveLog("SYSTEM", "system@mpva.ng", action, "User", event.getAggregateId(),
                action + ": " + event.getRole().name());
    }

    @Async
    @EventListener
    public void handleUserStatusChanged(UserStatusChangedEvent event) {
        log.info("Audit: User status changed: {} from {} to {}", event.getAggregateId(), event.getPreviousStatus(), event.getNewStatus());
        saveLog("SYSTEM", "system@mpva.ng", "STATUS_CHANGED", "User", event.getAggregateId(),
                "Status changed to " + event.getNewStatus().name());
    }

    @Async
    @EventListener
    public void handleUserLocked(UserLockedEvent event) {
        log.info("Audit: User locked: {}", event.getAggregateId());
        saveLog("SYSTEM", "system@mpva.ng", "USER_LOCKED", "User", event.getAggregateId(),
                "Account locked due to multiple failed login attempts");
    }

    private void saveLog(String actorId, String actorEmail, String action, String resource, String resourceId, String details) {
        try {
            AuditLog auditLog = AuditLog.record(actorId, actorEmail, action, resource, resourceId, details, "SYSTEM");
            auditLogRepository.save(auditLog);
        } catch (Exception e) {
            log.error("Failed to save audit log: {}", e.getMessage());
        }
    }
}
