package com.mpva.legal.infrastructure.persistence;

import com.mpva.legal.domain.aggregate.LegalReview;
import com.mpva.legal.domain.aggregate.LegalReviewStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface LegalReviewRepository extends JpaRepository<LegalReview, String> {

    Optional<LegalReview> findByVerificationIdAndDeletedFalse(String verificationId);

    Page<LegalReview> findAllByReviewerIdAndDeletedFalse(String reviewerId, Pageable pageable);

    Page<LegalReview> findAllByStatusAndDeletedFalse(LegalReviewStatus status, Pageable pageable);
}
