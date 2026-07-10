package com.mpva.property.domain.entity;

import com.mpva.shared.domain.BaseEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@Entity
@Table(name = "property_documents", indexes = {
        @Index(name = "idx_prop_docs_property_id", columnList = "property_id"),
        @Index(name = "idx_prop_docs_type", columnList = "document_type")
})
public class PropertyDocument extends BaseEntity {

    @Column(name = "property_id", nullable = false, length = 36)
    private String propertyId;

    @Enumerated(EnumType.STRING)
    @Column(name = "document_type", nullable = false, length = 50)
    private DocumentType documentType;

    @Column(name = "document_name", nullable = false, length = 255)
    private String documentName;

    @Column(name = "file_key", nullable = false, length = 500)
    private String fileKey;

    @Column(name = "content_type", length = 100)
    private String contentType;

    @Column(name = "file_size_bytes")
    private Long fileSizeBytes;

    @Column(name = "issue_date")
    private LocalDate issueDate;

    @Column(name = "expiry_date")
    private LocalDate expiryDate;

    @Column(name = "issuing_authority", length = 255)
    private String issuingAuthority;

    @Column(name = "document_number", length = 100)
    private String documentNumber;

    @Column(name = "verified", nullable = false)
    private boolean verified = false;

    protected PropertyDocument() {}

    public static PropertyDocument create(String propertyId, DocumentType documentType,
                                           String documentName, String fileKey,
                                           String contentType, Long fileSizeBytes) {
        PropertyDocument doc = new PropertyDocument();
        doc.propertyId = propertyId;
        doc.documentType = documentType;
        doc.documentName = documentName;
        doc.fileKey = fileKey;
        doc.contentType = contentType;
        doc.fileSizeBytes = fileSizeBytes;
        return doc;
    }

    public void markVerified() {
        this.verified = true;
    }
}
