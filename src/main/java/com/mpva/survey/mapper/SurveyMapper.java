package com.mpva.survey.mapper;

import com.mpva.survey.application.dto.SurveyDtos;
import com.mpva.survey.domain.aggregate.SurveyInspection;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface SurveyMapper {
    SurveyDtos.SurveyResponse toResponse(SurveyInspection inspection);
}
