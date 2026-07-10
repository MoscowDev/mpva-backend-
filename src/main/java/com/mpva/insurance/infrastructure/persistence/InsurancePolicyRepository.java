package com.mpva.insurance.infrastructure.persistence;

import com.mpva.insurance.domain.aggregate.InsurancePolicy;
import com.mpva.insurance.domain.aggregate.PolicyStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface InsurancePolicyRepository extends JpaRepository<InsurancePolicy, String> {

    Optional<InsurancePolicy> findByPolicyNumberAndDeletedFalse(String policyNumber);

    Optional<InsurancePolicy> findByPropertyIdAndStatusAndDeletedFalse(String propertyId, PolicyStatus status);

    Page<InsurancePolicy> findAllByOwnerIdAndDeletedFalse(String ownerId, Pageable pageable);

    Page<InsurancePolicy> findAllByStatusAndDeletedFalse(PolicyStatus status, Pageable pageable);

    @Query("SELECT p FROM InsurancePolicy p WHERE p.deleted = false AND p.status = 'ACTIVE' AND p.expiryDate <= :date")
    List<InsurancePolicy> findExpiringBefore(@Param("date") LocalDate date);

    boolean existsByPropertyIdAndStatusAndDeletedFalse(String propertyId, PolicyStatus status);
}
