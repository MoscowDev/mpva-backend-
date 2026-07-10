package com.mpva.document.application.dto;

import com.mpva.document.domain.entity.DocumentType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public final class DocumentDtos {

    private DocumentDtos() {}

    public record CreateDocumentRequest(
            @NotNull DocumentType type,
            @NotBlank String fileUrl,
            String propertyId,
            String verificationRequestId,
            String sellerId
    ) {}

    public record DocumentResponse(
            String id,
            DocumentType documentType,
            String fileUrl,
            boolean verified,
            String propertyId,
            String verificationRequestId,
            String sellerId
    ) {}
}
