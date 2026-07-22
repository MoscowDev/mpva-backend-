package com.mpva.property.application.service;

import com.mpva.property.application.dto.PropertyDtos;
import com.mpva.property.domain.aggregate.Property;
import com.mpva.property.domain.aggregate.PropertyStatus;
import com.mpva.property.domain.aggregate.PropertyType;
import com.mpva.property.domain.entity.DocumentType;
import com.mpva.property.domain.entity.PropertyDocument;
import com.mpva.property.domain.valueobject.PropertyLocation;
import com.mpva.property.infrastructure.persistence.PropertyDocumentRepository;
import com.mpva.property.infrastructure.persistence.PropertyRepository;
import com.mpva.property.mapper.PropertyMapper;
import com.mpva.shared.api.PagedResponse;
import com.mpva.shared.domain.DomainEventPublisher;
import com.mpva.user.infrastructure.persistence.UserRepository;
import com.mpva.shared.exception.BusinessRuleViolationException;
import com.mpva.shared.exception.ForbiddenException;
import com.mpva.shared.exception.ResourceNotFoundException;
import com.mpva.shared.storage.StorageService;
import com.mpva.shared.storage.StoredFile;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@Slf4j
@Service
@Transactional
public class PropertyService {

    private final PropertyRepository propertyRepository;
    private final PropertyDocumentRepository documentRepository;
    private final PropertyMapper propertyMapper;
    private final StorageService storageService;
    private final DomainEventPublisher eventPublisher;
    private final UserRepository userRepository;

    public PropertyService(PropertyRepository propertyRepository,
                           PropertyDocumentRepository documentRepository,
                           PropertyMapper propertyMapper,
                           StorageService storageService,
                           DomainEventPublisher eventPublisher,
                           UserRepository userRepository) {
        this.propertyRepository = propertyRepository;
        this.documentRepository = documentRepository;
        this.propertyMapper = propertyMapper;
        this.storageService = storageService;
        this.eventPublisher = eventPublisher;
        this.userRepository = userRepository;
    }

    private String resolveUserId(String email) {
        return userRepository.findByEmailAndDeletedFalse(email)
                .map(com.mpva.user.domain.aggregate.User::getId)
                .orElseThrow(() -> new ResourceNotFoundException("User", email));
    }

    public PropertyDtos.PropertyResponse createProperty(String requesterEmail, PropertyDtos.CreatePropertyRequest request) {
        String ownerId;
        if (request.ownerId() != null && !request.ownerId().isBlank()) {
            ownerId = request.ownerId();
        } else {
            ownerId = resolveUserId(requesterEmail);
        }
        PropertyLocation location = new PropertyLocation(
                request.streetAddress(), request.city(),
                request.localGovernmentArea(), request.state(), "Nigeria",
                null
        );

        Property property = Property.create(ownerId, request.title(), request.propertyType(), location, request.isExternal());
        property.updateDetails(null, request.description(), null,
                request.estimatedValue(), request.bedrooms(), request.bathrooms(), request.yearBuilt());

        property = propertyRepository.save(property);
        eventPublisher.publishAll(property);

        log.info("Property created: {} by owner: {}", property.getId(), ownerId);
        return propertyMapper.toResponse(property);
    }

    @Transactional(readOnly = true)
    public PropertyDtos.PropertyResponse findById(String propertyId) {
        return propertyMapper.toResponse(getProperty(propertyId));
    }

    @Transactional(readOnly = true)
    public PagedResponse<PropertyDtos.PropertyResponse> findByOwner(String ownerEmail, Pageable pageable) {
        String ownerId = resolveUserId(ownerEmail);
        Page<PropertyDtos.PropertyResponse> page = propertyRepository
                .findAllByOwnerIdAndDeletedFalse(ownerId, pageable)
                .map(propertyMapper::toResponse);
        return PagedResponse.from(page);
    }

    @Transactional(readOnly = true)
    @PreAuthorize("permitAll()")
    public PagedResponse<PropertyDtos.PropertyResponse> searchProperties(
            PropertyDtos.PropertySearchRequest searchRequest, Pageable pageable) {
        Page<PropertyDtos.PropertyResponse> page = propertyRepository
                .search(searchRequest.status(), searchRequest.propertyType(),
                        searchRequest.state(), searchRequest.ownerId(), pageable)
                .map(propertyMapper::toResponse);
        return PagedResponse.from(page);
    }

    public PropertyDtos.PropertyResponse updateProperty(String propertyId, String requestingUserEmail,
                                                         PropertyDtos.UpdatePropertyRequest request) {
        Property property = getProperty(propertyId);
        assertOwnership(property, resolveUserId(requestingUserEmail));

        property.updateDetails(request.title(), request.description(), request.propertyType(),
                request.estimatedValue(), request.bedrooms(), request.bathrooms(), request.yearBuilt());

        return propertyMapper.toResponse(propertyRepository.save(property));
    }

    public PropertyDtos.PropertyResponse submitProperty(String propertyId, String requestingUserEmail) {
        Property property = getProperty(propertyId);
        assertOwnership(property, resolveUserId(requestingUserEmail));
        property.submit();
        property = propertyRepository.save(property);
        eventPublisher.publishAll(property);
        return propertyMapper.toResponse(property);
    }

    public PropertyDtos.DocumentResponse uploadDocument(String propertyId, String requestingUserEmail,
                                                         DocumentType documentType, String documentName,
                                                         MultipartFile file) throws IOException {
        Property property = getProperty(propertyId);
        assertOwnership(property, resolveUserId(requestingUserEmail));

        if (property.getStatus() != PropertyStatus.DRAFT && property.getStatus() != PropertyStatus.REJECTED) {
            throw new BusinessRuleViolationException("Documents can only be uploaded for DRAFT or REJECTED properties");
        }

        StoredFile stored = storageService.store(
                file.getInputStream(), file.getOriginalFilename(),
                file.getContentType(), "properties/" + propertyId + "/documents"
        );

        PropertyDocument document = PropertyDocument.create(
                propertyId, documentType, documentName,
                stored.fileKey(), stored.contentType(), stored.sizeBytes()
        );

        property.addDocument(document);
        propertyRepository.save(property);

        return propertyMapper.toDocumentResponse(document);
    }

    public void deleteDocument(String propertyId, String documentId, String requestingUserEmail) {
        Property property = getProperty(propertyId);
        assertOwnership(property, resolveUserId(requestingUserEmail));

        PropertyDocument document = documentRepository
                .findByIdAndPropertyIdAndDeletedFalse(documentId, propertyId)
                .orElseThrow(() -> new ResourceNotFoundException("Document", documentId));

        storageService.delete(document.getFileKey());
        property.removeDocument(documentId);
        propertyRepository.save(property);
    }

    public void deleteProperty(String propertyId, String requestingUserEmail) {
        Property property = getProperty(propertyId);
        String userId = resolveUserId(requestingUserEmail);
        assertOwnership(property, userId);

        if (property.getStatus() == PropertyStatus.UNDER_VERIFICATION) {
            throw new BusinessRuleViolationException("Cannot delete a property that is currently under verification");
        }

        property.softDelete(userId);
        propertyRepository.save(property);
    }

    @Transactional
    public void markPropertyInEscrow(String propertyId) {
        Property property = getProperty(propertyId);
        property.markInEscrow();
        Property saved = propertyRepository.save(property);
        eventPublisher.publishAll(saved);
    }

    @Transactional
    public void markPropertySold(String propertyId) {
        Property property = getProperty(propertyId);
        property.markSold();
        Property saved = propertyRepository.save(property);
        eventPublisher.publishAll(saved);
    }

    private Property getProperty(String propertyId) {
        return propertyRepository.findByIdAndDeletedFalse(propertyId)
                .orElseThrow(() -> new ResourceNotFoundException("Property", propertyId));
    }

    private void assertOwnership(Property property, String userId) {
        if (!property.getOwnerId().equals(userId)) {
            throw new ForbiddenException("You do not have permission to access this property");
        }
    }
}
