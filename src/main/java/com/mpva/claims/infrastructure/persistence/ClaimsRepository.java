package com.mpva.claims.infrastructure.persistence;

import com.mpva.claims.domain.aggregate.ClaimStatus;
import com.mpva.claims.domain.aggregate.InsuranceClaim;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ClaimsRepository extends JpaRepository<InsuranceClaim, String> {
    Optional<InsuranceClaim> findByClaimNumberAndDeletedFalse(String claimNumber);
    Page<InsuranceClaim> findAllByOwnerIdAndDeletedFalse(String ownerId, Pageable pageable);
    Page<InsuranceClaim> findAllByStatusAndDeletedFalse(ClaimStatus status, Pageable pageable);
    Page<InsuranceClaim> findAllByPolicyIdAndDeletedFalse(String policyId, Pageable pageable);
}
