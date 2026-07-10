package com.mpva.document.mapper;

import com.mpva.document.application.dto.DocumentDtos;
import com.mpva.document.domain.entity.Document;
import com.mpva.document.domain.entity.DocumentType;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-07-03T22:41:42+0100",
    comments = "version: 1.5.5.Final, compiler: javac, environment: Java 24.0.2 (Oracle Corporation)"
)
@Component
public class DocumentMapperImpl implements DocumentMapper {

    @Override
    public DocumentDtos.DocumentResponse toResponse(Document document) {
        if ( document == null ) {
            return null;
        }

        String id = null;
        DocumentType documentType = null;
        String fileUrl = null;
        boolean verified = false;
        String propertyId = null;
        String verificationRequestId = null;
        String sellerId = null;

        id = document.getId();
        documentType = document.getDocumentType();
        fileUrl = document.getFileUrl();
        verified = document.isVerified();
        propertyId = document.getPropertyId();
        verificationRequestId = document.getVerificationRequestId();
        sellerId = document.getSellerId();

        DocumentDtos.DocumentResponse documentResponse = new DocumentDtos.DocumentResponse( id, documentType, fileUrl, verified, propertyId, verificationRequestId, sellerId );

        return documentResponse;
    }

    @Override
    public Document toEntity(DocumentDtos.CreateDocumentRequest request) {
        if ( request == null ) {
            return null;
        }

        Document document = new Document();

        document.setFileUrl( request.fileUrl() );
        document.setPropertyId( request.propertyId() );
        document.setVerificationRequestId( request.verificationRequestId() );
        document.setSellerId( request.sellerId() );

        return document;
    }
}
