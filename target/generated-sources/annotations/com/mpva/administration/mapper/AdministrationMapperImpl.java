package com.mpva.administration.mapper;

import com.mpva.administration.application.dto.AdministrationDtos;
import com.mpva.administration.domain.aggregate.AuditLog;
import com.mpva.administration.domain.aggregate.PlatformConfig;
import java.time.Instant;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-07-03T22:41:42+0100",
    comments = "version: 1.5.5.Final, compiler: javac, environment: Java 24.0.2 (Oracle Corporation)"
)
@Component
public class AdministrationMapperImpl implements AdministrationMapper {

    @Override
    public AdministrationDtos.AuditLogResponse toResponse(AuditLog log) {
        if ( log == null ) {
            return null;
        }

        String id = null;
        String actorId = null;
        String actorEmail = null;
        String action = null;
        String resource = null;
        String resourceId = null;
        String details = null;
        String ipAddress = null;
        Instant timestamp = null;

        id = log.getId();
        actorId = log.getActorId();
        actorEmail = log.getActorEmail();
        action = log.getAction();
        resource = log.getResource();
        resourceId = log.getResourceId();
        details = log.getDetails();
        ipAddress = log.getIpAddress();
        timestamp = log.getTimestamp();

        AdministrationDtos.AuditLogResponse auditLogResponse = new AdministrationDtos.AuditLogResponse( id, actorId, actorEmail, action, resource, resourceId, details, ipAddress, timestamp );

        return auditLogResponse;
    }

    @Override
    public AdministrationDtos.PlatformConfigResponse toResponse(PlatformConfig config) {
        if ( config == null ) {
            return null;
        }

        String id = null;
        String configKey = null;
        String configValue = null;
        String description = null;
        String category = null;

        id = config.getId();
        configKey = config.getConfigKey();
        configValue = config.getConfigValue();
        description = config.getDescription();
        category = config.getCategory();

        AdministrationDtos.PlatformConfigResponse platformConfigResponse = new AdministrationDtos.PlatformConfigResponse( id, configKey, configValue, description, category );

        return platformConfigResponse;
    }
}
