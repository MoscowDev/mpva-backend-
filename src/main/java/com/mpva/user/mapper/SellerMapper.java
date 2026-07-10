package com.mpva.user.mapper;

import com.mpva.user.application.dto.SellerDtos;
import com.mpva.user.domain.aggregate.Seller;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface SellerMapper {
    SellerDtos.SellerResponse toResponse(Seller seller);
}
