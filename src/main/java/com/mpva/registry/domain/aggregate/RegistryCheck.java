package com.mpva.registry.domain.aggregate;

import com.mpva.registry.domain.event.RegistryCheckCompletedEvent;
import com.mpva.shared.domain.AggregateRoot;
import com.mpva.shared.exception.BusinessRuleViolationException;
import jakarta.persistence.*;
import lombok.Getter;

import java.time.Instant;

@Getter
@Entity
@Table(name = "registry_checks", indexes = {
        @Index(name = "idx_rc_property_id", columnList = "property_id"),
        @Index(name = "idx_rc_verification_id", columnList = "verification_id"),
        @Index(name = "idx_rc_status", columnList = "status")
})
public class RegistryCheck extends AggregateRoot {

    @Column(name = "property_id", nullable = false, length = 36)
    private String propertyId;

    @Column(name = "verification_id", nullable = false, length = 36)
    private String verificationId;

    @Column(name = "officer_id", length = 36)
    private String officerId;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 30)
    private RegistryCheckStatus status;

    @Column(name = "registry_name", length = 200)
    private String registryName;

    @Column(name = "registry_reference", length = 100)
    private String registryReference;

    @Column(name = "registered_owner_name", length = 200)
    private String registeredOwnerName;

    @Column(name = "registered_owner_matches", nullable = false)
    private boolean registeredOwnerMatches = false;

    @Column(name = "plot_number_verified", nullable = false)
    private boolean plotNumberVerified = false;

    @Column(name = "has_government_acquisition", nullable = false)
    private boolean hasGovernmentAcquisition = false;

    @Column(name = "discrepancy_notes", columnDefinition = "TEXT")
    private String discrepancyNotes;

    @Column(name = "manual_verification_notes", columnDefinition = "TEXT")
    private String manualVerificationNotes;

    @Column(name = "completed_at")
    private Instant completedAt;

    protected RegistryCheck() {}

    public static RegistryCheck create(String propertyId, String verificationId, String officerId) {
        RegistryCheck rc = new RegistryCheck();
        rc.propertyId = propertyId;
        rc.verificationId = verificationId;
        rc.officerId = officerId;
        rc.status = RegistryCheckStatus.PENDING;
        return rc;
    }

    public void startCheck() {
        if (status != RegistryCheckStatus.PENDING) {
            throw new BusinessRuleViolationException("Registry check must be PENDING to start");
        }
        this.status = RegistryCheckStatus.IN_PROGRESS;
    }

    public void complete(String registryName, String registryReference, String registeredOwnerName,
                          boolean ownerMatches, boolean plotVerified, boolean hasGovAcquisition,
                          RegistryCheckStatus outcome, String discrepancyNotes) {
        if (status != RegistryCheckStatus.IN_PROGRESS) {
            throw new BusinessRuleViolationException("Registry check must be IN_PROGRESS to complete");
        }
        this.registryName = registryName;
        this.registryReference = registryReference;
        this.registeredOwnerName = registeredOwnerName;
        this.registeredOwnerMatches = ownerMatches;
        this.plotNumberVerified = plotVerified;
        this.hasGovernmentAcquisition = hasGovAcquisition;
        this.discrepancyNotes = discrepancyNotes;
        this.status = outcome;
        this.completedAt = Instant.now();

        registerEvent(new RegistryCheckCompletedEvent(getId(), verificationId, propertyId, outcome));
    }
}
