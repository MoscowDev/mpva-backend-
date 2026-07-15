package com.mpva.user.mapper;

import com.mpva.user.application.dto.BuyerDtos;
import com.mpva.user.domain.aggregate.Buyer;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface BuyerMapper {
    @Mapping(target = "email", source = "user.email")
    @Mapping(target = "name", source = "user.name")
    @Mapping(target = "status", source = "user.status")
    @Mapping(target = "role", source = "user.profileType")
    BuyerDtos.BuyerResponse toResponse(Buyer buyer);
}
