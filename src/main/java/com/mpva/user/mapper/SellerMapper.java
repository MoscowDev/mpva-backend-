package com.mpva.user.mapper;

import com.mpva.user.application.dto.SellerDtos;
import com.mpva.user.domain.aggregate.Seller;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface SellerMapper {
    @Mapping(target = "email", source = "user.email")
    @Mapping(target = "name", source = "user.name")
    @Mapping(target = "status", source = "user.status")
    @Mapping(target = "role", source = "user.profileType")
    SellerDtos.SellerResponse toResponse(Seller seller);
}
