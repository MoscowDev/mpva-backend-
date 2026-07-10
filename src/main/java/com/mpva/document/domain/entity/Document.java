package com.mpva.document.domain.entity;

import com.mpva.shared.domain.AggregateRoot;
import com.mpva.property.domain.aggregate.Property;
import com.mpva.verification.domain.aggregate.VerificationRequest;
import com.mpva.user.domain.aggregate.Seller;
import com.mpva.document.domain.event.DocumentUploadedEvent;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.util.UUID;

@Getter
@Setter
@Entity
@Table(name = "documents")
public class Document extends AggregateRoot {

    @Enumerated(EnumType.STRING)
    @Column(name = "document_type", nullable = false)
    private DocumentType documentType;

    @Column(name = "file_url", nullable = false, length = 500)
    private String fileUrl;

    @Column(name = "is_verified", nullable = false)
    private boolean verified = false;

    @Column(name = "property_id", length = 36)
    private String propertyId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "property_id", insertable = false, updatable = false)
    private Property property;

    @Column(name = "verification_request_id", length = 36)
    private String verificationRequestId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "verification_request_id", insertable = false, updatable = false)
    private VerificationRequest verificationRequest;

    @Column(name = "seller_id", length = 36)
    private String sellerId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "seller_id", insertable = false, updatable = false)
    private Seller seller;

    public Document() {}

    public static Document create(DocumentType type, String fileUrl, String propertyId, String verificationRequestId, String sellerId) {
        Document doc = new Document();
        doc.setId(UUID.randomUUID().toString());
        doc.documentType = type;
        doc.fileUrl = fileUrl;
        doc.propertyId = propertyId;
        doc.verificationRequestId = verificationRequestId;
        doc.sellerId = sellerId;
        doc.verified = false;
        
        doc.registerEvent(new DocumentUploadedEvent(doc.getId(), doc.getFileUrl(), doc.getDocumentType().name()));
        return doc;
    }

    public void upload(String url) {
        this.fileUrl = url;
    }

    public void verify() {
        this.verified = true;
    }
}
