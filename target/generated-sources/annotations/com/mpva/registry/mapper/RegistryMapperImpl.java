package com.mpva.registry.mapper;

import com.mpva.registry.application.dto.RegistryDtos;
import com.mpva.registry.domain.aggregate.RegistryCheck;
import com.mpva.registry.domain.aggregate.RegistryCheckStatus;
import java.time.Instant;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-07-03T22:41:42+0100",
    comments = "version: 1.5.5.Final, compiler: javac, environment: Java 24.0.2 (Oracle Corporation)"
)
@Component
public class RegistryMapperImpl implements RegistryMapper {

    @Override
    public RegistryDtos.RegistryCheckResponse toResponse(RegistryCheck check) {
        if ( check == null ) {
            return null;
        }

        String id = null;
        String propertyId = null;
        String verificationId = null;
        String officerId = null;
        RegistryCheckStatus status = null;
        String registryName = null;
        String registryReference = null;
        String registeredOwnerName = null;
        boolean registeredOwnerMatches = false;
        boolean plotNumberVerified = false;
        boolean hasGovernmentAcquisition = false;
        String discrepancyNotes = null;
        Instant completedAt = null;
        Instant createdAt = null;

        id = check.getId();
        propertyId = check.getPropertyId();
        verificationId = check.getVerificationId();
        officerId = check.getOfficerId();
        status = check.getStatus();
        registryName = check.getRegistryName();
        registryReference = check.getRegistryReference();
        registeredOwnerName = check.getRegisteredOwnerName();
        registeredOwnerMatches = check.isRegisteredOwnerMatches();
        plotNumberVerified = check.isPlotNumberVerified();
        hasGovernmentAcquisition = check.isHasGovernmentAcquisition();
        discrepancyNotes = check.getDiscrepancyNotes();
        completedAt = check.getCompletedAt();
        createdAt = check.getCreatedAt();

        RegistryDtos.RegistryCheckResponse registryCheckResponse = new RegistryDtos.RegistryCheckResponse( id, propertyId, verificationId, officerId, status, registryName, registryReference, registeredOwnerName, registeredOwnerMatches, plotNumberVerified, hasGovernmentAcquisition, discrepancyNotes, completedAt, createdAt );

        return registryCheckResponse;
    }
}
