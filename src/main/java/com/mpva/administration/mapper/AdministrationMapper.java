package com.mpva.administration.mapper;

import com.mpva.administration.application.dto.AdministrationDtos;
import com.mpva.administration.domain.aggregate.AuditLog;
import com.mpva.administration.domain.aggregate.PlatformConfig;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface AdministrationMapper {

    AdministrationDtos.AuditLogResponse toResponse(AuditLog log);

    AdministrationDtos.PlatformConfigResponse toResponse(PlatformConfig config);
}
