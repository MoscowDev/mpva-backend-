package com.mpva.registry.application.service;

import com.mpva.registry.application.dto.RegistryDtos;
import com.mpva.registry.domain.aggregate.RegistryCheck;
import com.mpva.registry.infrastructure.persistence.RegistryCheckRepository;
import com.mpva.registry.mapper.RegistryMapper;
import com.mpva.shared.domain.DomainEventPublisher;
import com.mpva.shared.exception.ResourceNotFoundException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@Transactional
public class RegistryService {

    private final RegistryCheckRepository registryCheckRepository;
    private final RegistryMapper registryMapper;
    private final DomainEventPublisher eventPublisher;

    public RegistryService(RegistryCheckRepository registryCheckRepository, RegistryMapper registryMapper,
                            DomainEventPublisher eventPublisher) {
        this.registryCheckRepository = registryCheckRepository;
        this.registryMapper = registryMapper;
        this.eventPublisher = eventPublisher;
    }

    @PreAuthorize("hasAuthority('PERMISSION_REGISTRY_CHECK')")
    public RegistryDtos.RegistryCheckResponse createCheck(RegistryDtos.CreateRegistryCheckRequest request) {
        RegistryCheck check = RegistryCheck.create(request.propertyId(), request.verificationId(), request.officerId());
        return registryMapper.toResponse(registryCheckRepository.save(check));
    }

    @Transactional(readOnly = true)
    public RegistryDtos.RegistryCheckResponse findByVerificationId(String verificationId) {
        return registryMapper.toResponse(
                registryCheckRepository.findByVerificationIdAndDeletedFalse(verificationId)
                        .orElseThrow(() -> new ResourceNotFoundException("RegistryCheck for verification", verificationId))
        );
    }

    @PreAuthorize("hasAuthority('PERMISSION_REGISTRY_CHECK')")
    public RegistryDtos.RegistryCheckResponse startCheck(String checkId) {
        RegistryCheck check = getCheck(checkId);
        check.startCheck();
        return registryMapper.toResponse(registryCheckRepository.save(check));
    }

    @PreAuthorize("hasAuthority('PERMISSION_REGISTRY_VERIFY')")
    public RegistryDtos.RegistryCheckResponse completeCheck(String checkId, RegistryDtos.CompleteRegistryCheckRequest request) {
        RegistryCheck check = getCheck(checkId);
        check.complete(request.registryName(), request.registryReference(), request.registeredOwnerName(),
                request.registeredOwnerMatches(), request.plotNumberVerified(),
                request.hasGovernmentAcquisition(), request.outcome(), request.discrepancyNotes());
        RegistryCheck saved = registryCheckRepository.save(check);
        eventPublisher.publishAll(saved);
        return registryMapper.toResponse(saved);
    }

    private RegistryCheck getCheck(String id) {
        return registryCheckRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("RegistryCheck", id));
    }
}
