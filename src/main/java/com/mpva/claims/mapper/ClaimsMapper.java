package com.mpva.claims.mapper;

import com.mpva.claims.application.dto.ClaimDtos;
import com.mpva.claims.domain.aggregate.InsuranceClaim;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface ClaimsMapper {
    ClaimDtos.ClaimResponse toResponse(InsuranceClaim claim);
}
