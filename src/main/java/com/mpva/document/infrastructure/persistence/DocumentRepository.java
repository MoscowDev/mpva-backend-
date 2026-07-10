package com.mpva.document.infrastructure.persistence;

import com.mpva.document.domain.entity.Document;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DocumentRepository extends JpaRepository<Document, String> {
    List<Document> findByPropertyIdAndDeletedFalse(String propertyId);
    List<Document> findByVerificationRequestIdAndDeletedFalse(String verificationRequestId);
    List<Document> findBySellerIdAndDeletedFalse(String sellerId);
}
