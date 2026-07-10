package com.mpva.trustscore.mapper;

import com.mpva.trustscore.application.dto.TrustScoreDtos;
import com.mpva.trustscore.domain.aggregate.RiskClassification;
import com.mpva.trustscore.domain.aggregate.TrustScore;
import java.time.Instant;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-07-03T22:41:42+0100",
    comments = "version: 1.5.5.Final, compiler: javac, environment: Java 24.0.2 (Oracle Corporation)"
)
@Component
public class TrustScoreMapperImpl implements TrustScoreMapper {

    @Override
    public TrustScoreDtos.TrustScoreResponse toResponse(TrustScore trustScore) {
        if ( trustScore == null ) {
            return null;
        }

        String id = null;
        String propertyId = null;
        String verificationId = null;
        String ownerId = null;
        int score = 0;
        RiskClassification riskClassification = null;
        int registryScore = 0;
        int legalScore = 0;
        int surveyScore = 0;
        int documentScore = 0;
        int historyScore = 0;
        boolean insuranceEligible = false;
        Instant calculatedAt = null;

        id = trustScore.getId();
        propertyId = trustScore.getPropertyId();
        verificationId = trustScore.getVerificationId();
        ownerId = trustScore.getOwnerId();
        score = trustScore.getScore();
        riskClassification = trustScore.getRiskClassification();
        registryScore = trustScore.getRegistryScore();
        legalScore = trustScore.getLegalScore();
        surveyScore = trustScore.getSurveyScore();
        documentScore = trustScore.getDocumentScore();
        historyScore = trustScore.getHistoryScore();
        insuranceEligible = trustScore.isInsuranceEligible();
        calculatedAt = trustScore.getCalculatedAt();

        TrustScoreDtos.TrustScoreResponse trustScoreResponse = new TrustScoreDtos.TrustScoreResponse( id, propertyId, verificationId, ownerId, score, riskClassification, registryScore, legalScore, surveyScore, documentScore, historyScore, insuranceEligible, calculatedAt );

        return trustScoreResponse;
    }
}
