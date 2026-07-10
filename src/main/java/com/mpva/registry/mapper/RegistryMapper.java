package com.mpva.registry.mapper;

import com.mpva.registry.application.dto.RegistryDtos;
import com.mpva.registry.domain.aggregate.RegistryCheck;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface RegistryMapper {
    RegistryDtos.RegistryCheckResponse toResponse(RegistryCheck check);
}
