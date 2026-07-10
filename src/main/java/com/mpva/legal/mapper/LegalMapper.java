package com.mpva.legal.mapper;

import com.mpva.legal.application.dto.LegalDtos;
import com.mpva.legal.domain.aggregate.LegalReview;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface LegalMapper {
    LegalDtos.LegalReviewResponse toResponse(LegalReview review);
}
