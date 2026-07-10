package com.mpva.insurance.mapper;

import com.mpva.insurance.application.dto.InsuranceDtos;
import com.mpva.insurance.domain.aggregate.InsurancePolicy;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface InsuranceMapper {
    InsuranceDtos.InsurancePolicyResponse toResponse(InsurancePolicy policy);
}
