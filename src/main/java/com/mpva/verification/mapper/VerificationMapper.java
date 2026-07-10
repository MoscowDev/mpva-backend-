package com.mpva.verification.mapper;

import com.mpva.verification.application.dto.VerificationDtos;
import com.mpva.verification.domain.aggregate.VerificationRequest;
import com.mpva.verification.domain.entity.VerificationTimeline;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface VerificationMapper {

    VerificationDtos.VerificationResponse toResponse(VerificationRequest request);

    @Mapping(target = "status", expression = "java(timeline.getStatus().name())")
    VerificationDtos.TimelineEntry toTimelineEntry(VerificationTimeline timeline);
}
