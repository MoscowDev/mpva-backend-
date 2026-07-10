package com.mpva.verification.application.service;

import com.mpva.shared.domain.DomainEventPublisher;
import com.mpva.shared.exception.DuplicateResourceException;
import com.mpva.verification.application.dto.VerificationDtos;
import com.mpva.verification.domain.aggregate.VerificationPriority;
import com.mpva.verification.domain.aggregate.VerificationRequest;
import com.mpva.verification.domain.aggregate.RequestStatus;
import com.mpva.verification.infrastructure.persistence.VerificationRepository;
import com.mpva.verification.mapper.VerificationMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class VerificationServiceTest {

    private VerificationService verificationService;

    @Mock private VerificationRepository verificationRepository;
    @Mock private VerificationMapper verificationMapper;
    @Mock private DomainEventPublisher eventPublisher;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        verificationService = new VerificationService(verificationRepository, verificationMapper, eventPublisher);
    }

    @Test
    void testCreateVerificationSuccess() {
        // Arrange
        String ownerId = "owner-123";
        VerificationDtos.CreateVerificationRequest request = new VerificationDtos.CreateVerificationRequest(
                "property-123",
                VerificationPriority.STANDARD
        );

        when(verificationRepository.findByPropertyIdAndDeletedFalse(request.propertyId())).thenReturn(Optional.empty());
        
        VerificationRequest savedRequest = VerificationRequest.create(
                request.propertyId(), null, ownerId, request.priority(), 72
        );
        when(verificationRepository.save(any(VerificationRequest.class))).thenReturn(savedRequest);

        VerificationDtos.VerificationResponse responseDto = new VerificationDtos.VerificationResponse(
                "request-123", "VR-12345", request.propertyId(), ownerId, null,
                RequestStatus.PENDING, null, request.priority(), null, null, null, null,
                null, null, false, false, false, 0, java.util.Collections.emptyList(), java.time.Instant.now()
        );
        when(verificationMapper.toResponse(any(VerificationRequest.class))).thenReturn(responseDto);

        // Act
        VerificationDtos.VerificationResponse result = verificationService.createVerification(ownerId, request);

        // Assert
        assertNotNull(result);
        assertEquals(RequestStatus.PENDING, result.status());
        verify(verificationRepository, times(1)).save(any(VerificationRequest.class));
        verify(eventPublisher, times(1)).publishAll(any(VerificationRequest.class));
    }

    @Test
    void testCreateVerificationDuplicateThrowsException() {
        // Arrange
        String ownerId = "owner-123";
        VerificationDtos.CreateVerificationRequest request = new VerificationDtos.CreateVerificationRequest(
                "property-123",
                VerificationPriority.STANDARD
        );
        
        VerificationRequest existingRequest = VerificationRequest.create(
                request.propertyId(), null, ownerId, request.priority(), 72
        );
        // Status is PENDING, which is active, so duplicate should throw
        when(verificationRepository.findByPropertyIdAndDeletedFalse(request.propertyId())).thenReturn(Optional.of(existingRequest));

        // Act & Assert
        assertThrows(DuplicateResourceException.class, () -> verificationService.createVerification(ownerId, request));
        verify(verificationRepository, never()).save(any(VerificationRequest.class));
    }
}
