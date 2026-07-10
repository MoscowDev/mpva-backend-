package com.mpva.trustscore.infrastructure.persistence;

import com.mpva.trustscore.domain.aggregate.RiskClassification;
import com.mpva.trustscore.domain.aggregate.TrustScore;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface TrustScoreRepository extends JpaRepository<TrustScore, String> {

    Optional<TrustScore> findByPropertyIdAndDeletedFalse(String propertyId);

    Optional<TrustScore> findByVerificationIdAndDeletedFalse(String verificationId);

    Page<TrustScore> findAllByRiskClassificationAndDeletedFalse(RiskClassification risk, Pageable pageable);

    Page<TrustScore> findAllByInsuranceEligibleTrueAndDeletedFalse(Pageable pageable);

    @Query("SELECT AVG(ts.score) FROM TrustScore ts WHERE ts.deleted = false")
    Double findAverageScore();

    @Query("SELECT COUNT(ts) FROM TrustScore ts WHERE ts.deleted = false AND ts.score >= :minScore")
    long countAboveScore(@Param("minScore") int minScore);
}
