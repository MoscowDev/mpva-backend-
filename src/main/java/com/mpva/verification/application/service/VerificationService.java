package com.mpva.verification.application.service;

import com.mpva.verification.application.dto.VerificationDtos;
import com.mpva.verification.domain.aggregate.VerificationPriority;
import com.mpva.verification.domain.aggregate.VerificationRequest;
import com.mpva.verification.domain.aggregate.RequestStatus;
import com.mpva.verification.infrastructure.persistence.VerificationRepository;
import com.mpva.verification.mapper.VerificationMapper;
import com.mpva.shared.api.PagedResponse;
import com.mpva.shared.domain.DomainEventPublisher;
import com.mpva.shared.exception.BusinessRuleViolationException;
import com.mpva.shared.exception.DuplicateResourceException;
import com.mpva.shared.exception.ResourceNotFoundException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@Transactional
public class VerificationService {

    private final VerificationRepository verificationRepository;
    private final VerificationMapper verificationMapper;
    private final DomainEventPublisher eventPublisher;

    // SLA hours per priority (these come from config in real deployment)
    private static final int STANDARD_SLA_HOURS = 72;
    private static final int EXPRESS_SLA_HOURS = 24;
    private static final int URGENT_SLA_HOURS = 8;

    public VerificationService(VerificationRepository verificationRepository,
                                VerificationMapper verificationMapper,
                                DomainEventPublisher eventPublisher) {
        this.verificationRepository = verificationRepository;
        this.verificationMapper = verificationMapper;
        this.eventPublisher = eventPublisher;
    }

    @PreAuthorize("hasAuthority('PERMISSION_VERIFICATION_REQUEST')")
    public VerificationDtos.VerificationResponse createVerification(
            String ownerId, VerificationDtos.CreateVerificationRequest request) {

        verificationRepository.findByPropertyIdAndDeletedFalse(request.propertyId()).ifPresent(existing -> {
            if (existing.getStatus() != RequestStatus.FAILED
                    && existing.getStatus() != RequestStatus.CANCELLED) {
                throw new DuplicateResourceException("An active verification already exists for this property");
            }
        });

        int slaDurationHours = switch (request.priority()) {
            case URGENT -> URGENT_SLA_HOURS;
            case EXPRESS -> EXPRESS_SLA_HOURS;
            default -> STANDARD_SLA_HOURS;
        };

        VerificationRequest verificationRequest = VerificationRequest.create(
                request.propertyId(), null, ownerId, request.priority(), slaDurationHours);

        verificationRequest = verificationRepository.save(verificationRequest);
        eventPublisher.publishAll(verificationRequest);

        log.info("Verification created: {} for property: {}", verificationRequest.getReference(), request.propertyId());
        return verificationMapper.toResponse(verificationRequest);
    }

    @Transactional(readOnly = true)
    public VerificationDtos.VerificationResponse findByReference(String reference) {
        return verificationMapper.toResponse(
                verificationRepository.findByReferenceAndDeletedFalse(reference)
                        .orElseThrow(() -> new ResourceNotFoundException("Verification", reference)));
    }

    @Transactional(readOnly = true)
    public VerificationDtos.VerificationResponse findByPropertyId(String propertyId) {
        return verificationMapper.toResponse(
                verificationRepository.findByPropertyIdAndDeletedFalse(propertyId)
                        .orElseThrow(() -> new ResourceNotFoundException("Verification for property", propertyId)));
    }

    @Transactional(readOnly = true)
    @PreAuthorize("hasAuthority('PERMISSION_VERIFICATION_ASSIGN')")
    public PagedResponse<VerificationDtos.VerificationResponse> findByStatus(
            RequestStatus status, Pageable pageable) {
        Page<VerificationDtos.VerificationResponse> page = verificationRepository
                .findAllByStatusAndDeletedFalse(status, pageable)
                .map(verificationMapper::toResponse);
        return PagedResponse.from(page);
    }

    @Transactional(readOnly = true)
    public PagedResponse<VerificationDtos.VerificationResponse> findByOwner(
            String ownerId, Pageable pageable) {
        Page<VerificationDtos.VerificationResponse> page = verificationRepository
                .findAllByOwnerIdAndDeletedFalse(ownerId, pageable)
                .map(verificationMapper::toResponse);
        return PagedResponse.from(page);
    }

    @PreAuthorize("hasAuthority('PERMISSION_VERIFICATION_ASSIGN')")
    public VerificationDtos.VerificationResponse assignOfficer(
            String verificationId, VerificationDtos.AssignOfficerRequest request) {
        VerificationRequest vr = getVerification(verificationId);
        vr.assign(request.officerId(), request.officerName());
        vr = verificationRepository.save(vr);
        eventPublisher.publishAll(vr);
        return verificationMapper.toResponse(vr);
    }

    @PreAuthorize("hasAuthority('PERMISSION_VERIFICATION_REVIEW')")
    public VerificationDtos.VerificationResponse markSurveyCompleted(
            String verificationId, String officerId, VerificationDtos.StepCompletionRequest request) {
        VerificationRequest vr = getVerification(verificationId);
        vr.markSurveyCompleted(officerId, request.notes());
        vr = verificationRepository.save(vr);
        eventPublisher.publishAll(vr);
        return verificationMapper.toResponse(vr);
    }

    @PreAuthorize("hasAuthority('PERMISSION_LEGAL_REVIEW')")
    public VerificationDtos.VerificationResponse markLegalReviewCompleted(
            String verificationId, String officerId, VerificationDtos.StepCompletionRequest request) {
        VerificationRequest vr = getVerification(verificationId);
        vr.markLegalReviewCompleted(officerId, request.notes());
        vr = verificationRepository.save(vr);
        eventPublisher.publishAll(vr);
        return verificationMapper.toResponse(vr);
    }

    @PreAuthorize("hasAuthority('PERMISSION_REGISTRY_CHECK')")
    public VerificationDtos.VerificationResponse markRegistryCheckCompleted(
            String verificationId, String officerId, VerificationDtos.StepCompletionRequest request) {
        VerificationRequest vr = getVerification(verificationId);
        vr.markRegistryCheckCompleted(officerId, request.notes());
        vr = verificationRepository.save(vr);
        eventPublisher.publishAll(vr);
        return verificationMapper.toResponse(vr);
    }

    @PreAuthorize("hasAuthority('PERMISSION_VERIFICATION_APPROVE')")
    public VerificationDtos.VerificationResponse completeVerification(
            String verificationId, String officerId, VerificationDtos.OutcomeRequest request) {
        VerificationRequest vr = getVerification(verificationId);
        vr.complete(officerId, request.notes());
        vr = verificationRepository.save(vr);
        eventPublisher.publishAll(vr);
        return verificationMapper.toResponse(vr);
    }

    @PreAuthorize("hasAuthority('PERMISSION_VERIFICATION_REJECT')")
    public VerificationDtos.VerificationResponse failVerification(
            String verificationId, String officerId, VerificationDtos.OutcomeRequest request) {
        VerificationRequest vr = getVerification(verificationId);
        vr.fail(officerId, request.notes());
        vr = verificationRepository.save(vr);
        eventPublisher.publishAll(vr);
        return verificationMapper.toResponse(vr);
    }

    @PreAuthorize("hasAuthority('PERMISSION_VERIFICATION_ESCALATE')")
    public VerificationDtos.VerificationResponse escalate(
            String verificationId, String escalatedBy, VerificationDtos.EscalationRequest request) {
        VerificationRequest vr = getVerification(verificationId);
        vr.escalate(escalatedBy, request.reason());
        vr = verificationRepository.save(vr);
        eventPublisher.publishAll(vr);
        return verificationMapper.toResponse(vr);
    }

    private VerificationRequest getVerification(String id) {
        return verificationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("VerificationRequest", id));
    }
}
