package com.mpva.reports.infrastructure.event;

import com.mpva.user.domain.aggregate.User;
import com.mpva.user.infrastructure.persistence.UserRepository;
import com.mpva.insurance.application.service.InsuranceService;
import com.mpva.insurance.domain.event.InsurancePurchasedEvent;
import com.mpva.property.domain.aggregate.Property;
import com.mpva.property.infrastructure.persistence.PropertyRepository;
import com.mpva.reports.application.ReportService;
import com.mpva.reports.domain.GeneratedReport;
import com.mpva.trustscore.domain.event.TrustScoreCalculatedEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.Map;

@Slf4j
@Component
public class ReportGenerationEventHandler {

    private final ReportService reportService;
    private final PropertyRepository propertyRepository;
    private final UserRepository userRepository;
    private final InsuranceService insuranceService;

    public ReportGenerationEventHandler(ReportService reportService,
                                        PropertyRepository propertyRepository,
                                        UserRepository userRepository,
                                        InsuranceService insuranceService) {
        this.reportService = reportService;
        this.propertyRepository = propertyRepository;
        this.userRepository = userRepository;
        this.insuranceService = insuranceService;
    }

    @Async
    @EventListener
    @Transactional
    public void onTrustScoreCalculated(TrustScoreCalculatedEvent event) {
        log.info("[REPORT EVENT] Received TrustScoreCalculatedEvent for property: {}", event.getPropertyId());
        
        Property property = propertyRepository.findByIdAndDeletedFalse(event.getPropertyId())
                .orElseThrow(() -> new RuntimeException("Property not found: " + event.getPropertyId()));
        
        User owner = userRepository.findByIdAndDeletedFalse(event.getOwnerId())
                .orElseThrow(() -> new RuntimeException("User not found: " + event.getOwnerId()));

        Map<String, Object> data = new HashMap<>();
        data.put("title", property.getTitle());
        data.put("propertyId", property.getId());
        data.put("ownerName", owner.getProfile().getFullName());
        data.put("email", owner.getEmail());
        data.put("phone", owner.getPhoneNumber());
        data.put("score", String.valueOf(event.getScore()));
        data.put("riskClassification", event.getRiskClassification().name());
        data.put("date", java.time.LocalDate.now().toString());

        try {
            // Generate Verification Report
            GeneratedReport rep = reportService.generateVerificationReport(
                    property.getId(), event.getAggregateId(), event.getOwnerId(), data
            );
            log.info("[REPORT EVENT] Automated verification report generated for property {}: key={}", 
                    property.getId(), rep.getFileKey());

            // If Trust Score is high enough, generate Trust Certificate
            if (event.getScore() >= 50) {
                GeneratedReport cert = reportService.generateTrustCertificate(
                        property.getId(), event.getOwnerId(), data
                );
                log.info("[REPORT EVENT] Automated trust certificate generated for property {}: key={}", 
                        property.getId(), cert.getFileKey());
            }
        } catch (Exception e) {
            log.error("[REPORT EVENT] Failed to generate property reports for property: {}", property.getId(), e);
        }
    }

    @Async
    @EventListener
    @Transactional
    public void onInsurancePurchased(InsurancePurchasedEvent event) {
        log.info("[REPORT EVENT] Received InsurancePurchasedEvent for policy: {}", event.getPolicyNumber());

        User owner = userRepository.findByIdAndDeletedFalse(event.getOwnerId())
                .orElseThrow(() -> new RuntimeException("User not found: " + event.getOwnerId()));

        Map<String, Object> data = new HashMap<>();
        data.put("policyId", event.getAggregateId());
        data.put("policyNumber", event.getPolicyNumber());
        data.put("propertyId", event.getPropertyId());
        data.put("ownerName", owner.getProfile().getFullName());
        data.put("coverageAmount", event.getCoverageAmount().toString());
        data.put("date", java.time.LocalDate.now().toString());

        try {
            GeneratedReport cert = reportService.generateInsuranceCertificate(
                    event.getAggregateId(), event.getOwnerId(), data
            );
            log.info("[REPORT EVENT] Automated insurance certificate generated for policy {}: key={}", 
                    event.getPolicyNumber(), cert.getFileKey());

            // Attach certificate to policy
            insuranceService.attachCertificate(event.getAggregateId(), cert.getFileKey());
        } catch (Exception e) {
            log.error("[REPORT EVENT] Failed to generate insurance certificate for policy: {}", event.getPolicyNumber(), e);
        }
    }
}
