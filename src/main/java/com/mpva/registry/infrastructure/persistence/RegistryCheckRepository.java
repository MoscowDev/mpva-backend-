package com.mpva.registry.infrastructure.persistence;

import com.mpva.registry.domain.aggregate.RegistryCheck;
import com.mpva.registry.domain.aggregate.RegistryCheckStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RegistryCheckRepository extends JpaRepository<RegistryCheck, String> {

    Optional<RegistryCheck> findByVerificationIdAndDeletedFalse(String verificationId);

    Optional<RegistryCheck> findByPropertyIdAndDeletedFalse(String propertyId);

    Page<RegistryCheck> findAllByOfficerIdAndDeletedFalse(String officerId, Pageable pageable);

    Page<RegistryCheck> findAllByStatusAndDeletedFalse(RegistryCheckStatus status, Pageable pageable);
}
