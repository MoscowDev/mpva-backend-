package com.mpva.document.application.service;

import com.mpva.document.application.dto.DocumentDtos;
import java.util.List;

public interface DocumentService {
    DocumentDtos.DocumentResponse createDocument(DocumentDtos.CreateDocumentRequest request);
    DocumentDtos.DocumentResponse getDocumentById(String id);
    List<DocumentDtos.DocumentResponse> getDocumentsByProperty(String propertyId);
    List<DocumentDtos.DocumentResponse> getDocumentsByVerification(String verificationRequestId);
    List<DocumentDtos.DocumentResponse> getDocumentsBySeller(String sellerId);
    DocumentDtos.DocumentResponse verifyDocument(String id);
    List<DocumentDtos.DocumentResponse> getAllDocuments();
}
