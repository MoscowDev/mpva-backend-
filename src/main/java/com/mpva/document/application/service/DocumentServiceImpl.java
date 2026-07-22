package com.mpva.document.application.service;

import com.mpva.document.application.dto.DocumentDtos;
import com.mpva.document.domain.entity.Document;
import com.mpva.document.domain.event.DocumentUploadedEvent;
import com.mpva.document.infrastructure.persistence.DocumentRepository;
import com.mpva.document.mapper.DocumentMapper;
import com.mpva.shared.domain.DomainEventPublisher;
import com.mpva.shared.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class DocumentServiceImpl implements DocumentService {

    private final DocumentRepository documentRepository;
    private final DocumentMapper documentMapper;
    private final DomainEventPublisher eventPublisher;

    public DocumentServiceImpl(DocumentRepository documentRepository,
                               DocumentMapper documentMapper,
                               DomainEventPublisher eventPublisher) {
        this.documentRepository = documentRepository;
        this.documentMapper = documentMapper;
        this.eventPublisher = eventPublisher;
    }

    @Override
    public DocumentDtos.DocumentResponse createDocument(DocumentDtos.CreateDocumentRequest request) {
        Document doc = Document.create(
                request.type(),
                request.fileUrl(),
                request.propertyId(),
                request.verificationRequestId(),
                request.sellerId()
        );
        doc = documentRepository.save(doc);
        eventPublisher.publishAll(doc);
        
        return documentMapper.toResponse(doc);
    }

    @Override
    @Transactional(readOnly = true)
    public DocumentDtos.DocumentResponse getDocumentById(String id) {
        Document doc = documentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Document", id));
        return documentMapper.toResponse(doc);
    }

    @Override
    @Transactional(readOnly = true)
    public List<DocumentDtos.DocumentResponse> getDocumentsByProperty(String propertyId) {
        return documentRepository.findByPropertyIdAndDeletedFalse(propertyId).stream()
                .map(documentMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<DocumentDtos.DocumentResponse> getDocumentsByVerification(String verificationRequestId) {
        return documentRepository.findByVerificationRequestIdAndDeletedFalse(verificationRequestId).stream()
                .map(documentMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<DocumentDtos.DocumentResponse> getDocumentsBySeller(String sellerId) {
        return documentRepository.findBySellerIdAndDeletedFalse(sellerId).stream()
                .map(documentMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    public DocumentDtos.DocumentResponse verifyDocument(String id) {
        Document doc = documentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Document", id));
        doc.verify();
        doc = documentRepository.save(doc);
        return documentMapper.toResponse(doc);
    }

    @Override
    @Transactional(readOnly = true)
    public List<DocumentDtos.DocumentResponse> getAllDocuments() {
        return documentRepository.findAll().stream()
                .map(documentMapper::toResponse)
                .collect(Collectors.toList());
    }
}
