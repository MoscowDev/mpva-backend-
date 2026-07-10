package com.mpva.property.infrastructure.persistence;

import com.mpva.property.domain.entity.DocumentType;
import com.mpva.property.domain.entity.PropertyDocument;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PropertyDocumentRepository extends JpaRepository<PropertyDocument, String> {

    List<PropertyDocument> findAllByPropertyIdAndDeletedFalse(String propertyId);

    Optional<PropertyDocument> findByIdAndPropertyIdAndDeletedFalse(String id, String propertyId);

    boolean existsByPropertyIdAndDocumentTypeAndDeletedFalse(String propertyId, DocumentType type);
}
