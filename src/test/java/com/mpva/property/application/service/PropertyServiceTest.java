package com.mpva.property.application.service;

import com.mpva.property.application.dto.PropertyDtos;
import com.mpva.property.domain.aggregate.Property;
import com.mpva.property.domain.aggregate.PropertyStatus;
import com.mpva.property.domain.aggregate.PropertyType;
import com.mpva.property.domain.entity.DocumentType;
import com.mpva.property.domain.entity.PropertyDocument;
import com.mpva.property.infrastructure.persistence.PropertyDocumentRepository;
import com.mpva.property.infrastructure.persistence.PropertyRepository;
import com.mpva.property.mapper.PropertyMapper;
import com.mpva.shared.domain.DomainEventPublisher;
import com.mpva.shared.exception.BusinessRuleViolationException;
import com.mpva.shared.exception.ResourceNotFoundException;
import com.mpva.shared.storage.StorageService;
import com.mpva.user.infrastructure.persistence.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import com.mpva.property.domain.valueobject.PropertyLocation;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class PropertyServiceTest {

    private PropertyService propertyService;
    private Property property;
    private PropertyLocation propertyLocation;  

    @Mock private PropertyRepository propertyRepository;
    @Mock private PropertyDocumentRepository documentRepository;
    @Mock private PropertyMapper propertyMapper;
    @Mock private StorageService storageService;
    @Mock private DomainEventPublisher eventPublisher;
    @Mock private UserRepository userRepository;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        propertyService = new PropertyService(
                propertyRepository, documentRepository, propertyMapper, storageService, eventPublisher, userRepository
        );
    }

    @Test
    void testCreatePropertySuccess() {
        // Arrange
        String ownerId = "owner-123";
        PropertyDtos.CreatePropertyRequest request = new PropertyDtos.CreatePropertyRequest(
                "Maitama Mansion",
                "Beautiful 5 bedroom mansion",
                PropertyType.RESIDENTIAL,
                "123 Gana St",
                "Maitama",
                "AMAC",
                "FCT",
                "Nigeria",
                "100001",
                BigDecimal.valueOf(150000000),
                5, 5, 2020, null,false
        );

        PropertyLocation location = new PropertyLocation(
        request.streetAddress(),
        request.city(),
        request.localGovernmentArea(),
        request.state(),
        request.country(),
        request.postalCode()
);

Property savedProperty = Property.create(
        ownerId,
        request.title(),
        request.propertyType(),
        location,
        false
);
        
        PropertyDtos.PropertyResponse responseDto = new PropertyDtos.PropertyResponse(
                "property-123", ownerId, request.title(), request.description(), request.propertyType(),
                PropertyStatus.DRAFT, request.streetAddress(), request.city(), request.localGovernmentArea(),
                request.state(), request.estimatedValue(), request.bedrooms(), request.bathrooms(),
                request.yearBuilt(), null, 0, java.util.Collections.emptyList(), java.time.Instant.now(), java.time.Instant.now(),false
        );
        when(propertyMapper.toResponse(any(Property.class))).thenReturn(responseDto);

        // Act
        PropertyDtos.PropertyResponse result = propertyService.createProperty(ownerId, request);

        // Assert
        assertNotNull(result);
        assertEquals("Maitama Mansion", result.title());
        assertEquals(PropertyStatus.DRAFT, result.status());
        verify(propertyRepository, times(1)).save(any(Property.class));
        verify(eventPublisher, times(1)).publishAll(any(Property.class));
    }

    @Test
    void testSubmitPropertyWithoutDocumentsThrowsException() {
        // Arrange
        String propertyId = "property-123";
        String ownerId = "owner-123";
        
        
        when(propertyRepository.findByIdAndDeletedFalse(propertyId)).thenReturn(Optional.of(property));PropertyLocation location = new PropertyLocation(
        "Street",
        "City",
        "LGA",
        "State",
        "Country",
        "PostalCode"
);

Property property = Property.create(
        ownerId,
        "Title",
        PropertyType.LAND,
        location,
        false
);

        // Act & Assert (Should fail because no documents are attached in DRAFT)
        assertThrows(BusinessRuleViolationException.class, () -> propertyService.submitProperty(propertyId, ownerId));
        verify(propertyRepository, never()).save(any(Property.class));
    }

    @Test
    void testSubmitPropertySuccess() {
        // Arrange
        String propertyId = "property-123";
        String ownerId = "owner-123";
        Property property = Property.create(ownerId, "Title", PropertyType.LAND, null, false);
        property.addDocument(PropertyDocument.create(propertyId, DocumentType.CERTIFICATE_OF_OCCUPANCY, "C of O", "fileKey", "application/pdf", 1024L));
        
        when(propertyRepository.findByIdAndDeletedFalse(propertyId)).thenReturn(Optional.of(property));
        when(propertyRepository.save(any(Property.class))).thenReturn(property);
        
        PropertyDtos.PropertyResponse responseDto = new PropertyDtos.PropertyResponse(
                propertyId, ownerId, "Title", "Description", PropertyType.LAND,
                PropertyStatus.SUBMITTED, "Street", "City", "LGA", "State",
                BigDecimal.ZERO, 0, 0, 0, null, 0, java.util.Collections.emptyList(), java.time.Instant.now(), java.time.Instant.now(), false
        );
        when(propertyMapper.toResponse(any(Property.class))).thenReturn(responseDto);

        // Act
        PropertyDtos.PropertyResponse result = propertyService.submitProperty(propertyId, ownerId);

        // Assert
        assertNotNull(result);
        assertEquals(PropertyStatus.SUBMITTED, result.status());
        verify(propertyRepository, times(1)).save(any(Property.class));
        verify(eventPublisher, times(1)).publishAll(any(Property.class));
    }
}
