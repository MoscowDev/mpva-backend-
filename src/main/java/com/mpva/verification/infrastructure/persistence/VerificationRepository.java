package com.mpva.verification.infrastructure.persistence;

import com.mpva.verification.domain.aggregate.VerificationRequest;
import com.mpva.verification.domain.aggregate.RequestStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface VerificationRepository extends JpaRepository<VerificationRequest, String> {

    Optional<VerificationRequest> findByReferenceAndDeletedFalse(String reference);

    Optional<VerificationRequest> findByPropertyIdAndDeletedFalse(String propertyId);

    Page<VerificationRequest> findAllByStatusAndDeletedFalse(RequestStatus status, Pageable pageable);

    Page<VerificationRequest> findAllByAssignedOfficerIdAndDeletedFalse(String officerId, Pageable pageable);

    Page<VerificationRequest> findAllByOwnerIdAndDeletedFalse(String ownerId, Pageable pageable);

    @Query("SELECT v FROM VerificationRequest v WHERE v.deleted = false AND v.dueDate < :now AND v.status NOT IN ('COMPLETED', 'FAILED', 'CANCELLED')")
    List<VerificationRequest> findOverdue(@Param("now") Instant now);

    @Query("SELECT COUNT(v) FROM VerificationRequest v WHERE v.deleted = false AND v.status = :status")
    long countByStatus(@Param("status") RequestStatus status);
}
