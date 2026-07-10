package com.mpva.document.domain.event;

import com.mpva.shared.domain.DomainEvent;

public class DocumentUploadedEvent extends DomainEvent {
    private final String fileUrl;
    private final String documentType;

    public DocumentUploadedEvent(String documentId, String fileUrl, String documentType) {
        super(documentId, "Document");
        this.fileUrl = fileUrl;
        this.documentType = documentType;
    }

    public String getFileUrl() { return fileUrl; }
    public String getDocumentType() { return documentType; }
}
