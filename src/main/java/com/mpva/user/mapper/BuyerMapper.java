package com.mpva.user.mapper;

import com.mpva.user.application.dto.BuyerDtos;
import com.mpva.user.domain.aggregate.Buyer;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface BuyerMapper {
    BuyerDtos.BuyerResponse toResponse(Buyer buyer);
}
