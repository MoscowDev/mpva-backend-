package com.mpva.property.infrastructure.persistence;

import com.mpva.property.domain.aggregate.Property;
import com.mpva.property.domain.aggregate.PropertyStatus;
import com.mpva.property.domain.aggregate.PropertyType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface PropertyRepository extends JpaRepository<Property, String> {

    Optional<Property> findByIdAndDeletedFalse(String id);

    Page<Property> findAllByOwnerIdAndDeletedFalse(String ownerId, Pageable pageable);

    Page<Property> findAllByStatusAndDeletedFalse(PropertyStatus status, Pageable pageable);

    Page<Property> findAllByDeletedFalse(Pageable pageable);

    Optional<Property> findByVerificationReferenceAndDeletedFalse(String verificationReference);

    @Query("""
            SELECT p FROM Property p WHERE p.deleted = false
            AND (:status IS NULL OR p.status = :status)
            AND (:propertyType IS NULL OR p.propertyType = :propertyType)
            AND (:state IS NULL OR p.location.state = :state)
            AND (:ownerId IS NULL OR p.ownerId = :ownerId)
            """)
    Page<Property> search(
            @Param("status") PropertyStatus status,
            @Param("propertyType") PropertyType propertyType,
            @Param("state") String state,
            @Param("ownerId") String ownerId,
            Pageable pageable);

    @Query("SELECT COUNT(p) FROM Property p WHERE p.deleted = false AND p.status = :status")
    long countByStatus(@Param("status") PropertyStatus status);

    boolean existsByIdAndOwnerIdAndDeletedFalse(String id, String ownerId);
}
