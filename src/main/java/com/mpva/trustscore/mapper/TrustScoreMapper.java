package com.mpva.trustscore.mapper;

import com.mpva.trustscore.application.dto.TrustScoreDtos;
import com.mpva.trustscore.domain.aggregate.TrustScore;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface TrustScoreMapper {
    TrustScoreDtos.TrustScoreResponse toResponse(TrustScore trustScore);
}
