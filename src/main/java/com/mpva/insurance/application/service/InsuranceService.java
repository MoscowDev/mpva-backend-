package com.mpva.insurance.application.service;

import com.mpva.insurance.application.dto.InsuranceDtos;
import com.mpva.insurance.domain.aggregate.InsurancePolicy;
import com.mpva.insurance.domain.aggregate.PolicyStatus;
import com.mpva.insurance.infrastructure.persistence.InsurancePolicyRepository;
import com.mpva.insurance.mapper.InsuranceMapper;
import com.mpva.shared.api.PagedResponse;
import com.mpva.shared.domain.DomainEventPublisher;
import com.mpva.shared.exception.BusinessRuleViolationException;
import com.mpva.shared.exception.ResourceNotFoundException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import org.springframework.data.domain.Pageable;

@Slf4j
@Service
@Transactional
public class InsuranceService {

    private static final int DEFAULT_COVERAGE_PERCENTAGE = 80;
    private static final int QUOTE_VALIDITY_DAYS = 30;
    private static final BigDecimal BASE_PREMIUM_RATE = new BigDecimal("0.015"); // 1.5% of coverage

    private final InsurancePolicyRepository policyRepository;
    private final InsuranceMapper insuranceMapper;
    private final DomainEventPublisher eventPublisher;

    public InsuranceService(InsurancePolicyRepository policyRepository, InsuranceMapper insuranceMapper,
                             DomainEventPublisher eventPublisher) {
        this.policyRepository = policyRepository;
        this.insuranceMapper = insuranceMapper;
        this.eventPublisher = eventPublisher;
    }

    @PreAuthorize("hasAuthority('PERMISSION_INSURANCE_QUOTE')")
    public InsuranceDtos.InsurancePolicyResponse generateQuote(InsuranceDtos.GenerateQuoteRequest request) {
        if (request.trustScore() < 50) {
            throw new BusinessRuleViolationException(
                    "Property trust score of " + request.trustScore() + " is below the minimum of 50 required for insurance eligibility");
        }

        if ("HIGH_RISK".equalsIgnoreCase(request.riskClassification())) {
            org.springframework.security.core.Authentication auth = 
                    org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication();
            boolean isOfficer = auth != null && auth.getAuthorities().stream()
                    .anyMatch(a -> a.getAuthority().equals("PERMISSION_INSURANCE_MANAGE"));
            if (!isOfficer) {
                throw new BusinessRuleViolationException(
                        "Property is classified as HIGH_RISK. Insurance eligibility is blocked pending manual Insurance Officer override.");
            }
            log.info("[INSURANCE] High risk property override applied by officer {}", auth.getName());
        }

        BigDecimal coverageAmount = request.propertyValue()
                .multiply(BigDecimal.valueOf(DEFAULT_COVERAGE_PERCENTAGE))
                .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);

        // Risk-adjusted premium: higher trust score = lower premium rate
        BigDecimal riskMultiplier = calculateRiskMultiplier(request.trustScore());
        BigDecimal annualPremium = coverageAmount.multiply(BASE_PREMIUM_RATE).multiply(riskMultiplier)
                .setScale(2, RoundingMode.HALF_UP);

        InsurancePolicy policy = InsurancePolicy.generateQuote(
                request.propertyId(), request.ownerId(), request.propertyValue(),
                request.trustScore(), request.riskClassification(),
                DEFAULT_COVERAGE_PERCENTAGE, annualPremium, QUOTE_VALIDITY_DAYS
        );
        policy.setBuyerId(request.buyerId());

        InsurancePolicy saved = policyRepository.save(policy);
        eventPublisher.publishAll(saved);

        log.info("[INSURANCE] Quote generated: {} | premium={}", saved.getPolicyNumber(), annualPremium);
        return insuranceMapper.toResponse(saved);
    }

    @PreAuthorize("hasAuthority('PERMISSION_INSURANCE_PURCHASE')")
    public InsuranceDtos.InsurancePolicyResponse activatePolicy(String policyId, InsuranceDtos.ActivatePolicyRequest request) {
        InsurancePolicy policy = getPolicy(policyId);
        policy.activate(request.paymentReference());
        InsurancePolicy saved = policyRepository.save(policy);
        eventPublisher.publishAll(saved);
        return insuranceMapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public InsuranceDtos.InsurancePolicyResponse findById(String policyId) {
        return insuranceMapper.toResponse(getPolicy(policyId));
    }

    @Transactional(readOnly = true)
    public InsuranceDtos.InsurancePolicyResponse findByPolicyNumber(String policyNumber) {
        return insuranceMapper.toResponse(
                policyRepository.findByPolicyNumberAndDeletedFalse(policyNumber)
                        .orElseThrow(() -> new ResourceNotFoundException("InsurancePolicy", policyNumber))
        );
    }

    @Transactional(readOnly = true)
    @PreAuthorize("hasAuthority('PERMISSION_INSURANCE_MANAGE')")
    public PagedResponse<InsuranceDtos.InsurancePolicyResponse> findByOwner(String ownerId, Pageable pageable) {
        return PagedResponse.from(policyRepository.findAllByOwnerIdAndDeletedFalse(ownerId, pageable)
                .map(insuranceMapper::toResponse));
    }

    @PreAuthorize("hasAuthority('PERMISSION_INSURANCE_MANAGE')")
    public InsuranceDtos.InsurancePolicyResponse cancelPolicy(String policyId, String reason) {
        InsurancePolicy policy = getPolicy(policyId);
        policy.cancel(reason);
        return insuranceMapper.toResponse(policyRepository.save(policy));
    }

    private BigDecimal calculateRiskMultiplier(int trustScore) {
        // Trust score 50-100 → multiplier 1.5 down to 0.5
        double normalised = (trustScore - 50.0) / 50.0; // 0 to 1
        double multiplier = 1.5 - normalised; // 1.5 (low trust) to 0.5 (high trust)
        return BigDecimal.valueOf(Math.max(0.5, Math.min(1.5, multiplier)));
    }

    private InsurancePolicy getPolicy(String id) {
        return policyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("InsurancePolicy", id));
    }

    public void attachCertificate(String policyId, String certificateKey) {
        InsurancePolicy policy = getPolicy(policyId);
        policy.attachCertificate(certificateKey);
        policyRepository.save(policy);
        log.info("[INSURANCE] Attached certificate {} to policy {}", certificateKey, policyId);
    }
}
