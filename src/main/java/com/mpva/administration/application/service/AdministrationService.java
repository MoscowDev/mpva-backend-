package com.mpva.administration.application.service;

import com.mpva.administration.application.dto.AdministrationDtos;
import com.mpva.administration.domain.aggregate.AuditLog;
import com.mpva.administration.domain.aggregate.PlatformConfig;
import com.mpva.administration.infrastructure.persistence.AuditLogRepository;
import com.mpva.administration.infrastructure.persistence.PlatformConfigRepository;
import com.mpva.administration.mapper.AdministrationMapper;
import com.mpva.claims.domain.aggregate.ClaimStatus;
import com.mpva.claims.infrastructure.persistence.ClaimsRepository;
import com.mpva.user.infrastructure.persistence.UserRepository;
import com.mpva.insurance.domain.aggregate.PolicyStatus;
import com.mpva.insurance.infrastructure.persistence.InsurancePolicyRepository;
import com.mpva.payments.domain.aggregate.PaymentPurpose;
import com.mpva.payments.infrastructure.persistence.PaymentRepository;
import com.mpva.property.domain.aggregate.PropertyStatus;
import com.mpva.property.infrastructure.persistence.PropertyRepository;
import com.mpva.shared.api.PagedResponse;
import com.mpva.shared.exception.ResourceNotFoundException;
import com.mpva.verification.domain.aggregate.RequestStatus;
import com.mpva.verification.infrastructure.persistence.VerificationRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@Transactional
public class AdministrationService {

    private final UserRepository userRepository;
    private final PropertyRepository propertyRepository;
    private final VerificationRepository verificationRepository;
    private final InsurancePolicyRepository policyRepository;
    private final ClaimsRepository claimsRepository;
    private final PaymentRepository paymentRepository;
    private final AuditLogRepository auditLogRepository;
    private final PlatformConfigRepository configRepository;
    private final AdministrationMapper adminMapper;

    @PersistenceContext
    private EntityManager entityManager;

    public AdministrationService(UserRepository userRepository,
                                 PropertyRepository propertyRepository,
                                 VerificationRepository verificationRepository,
                                 InsurancePolicyRepository policyRepository,
                                 ClaimsRepository claimsRepository,
                                 PaymentRepository paymentRepository,
                                 AuditLogRepository auditLogRepository,
                                 PlatformConfigRepository configRepository,
                                 AdministrationMapper adminMapper) {
        this.userRepository = userRepository;
        this.propertyRepository = propertyRepository;
        this.verificationRepository = verificationRepository;
        this.policyRepository = policyRepository;
        this.claimsRepository = claimsRepository;
        this.paymentRepository = paymentRepository;
        this.auditLogRepository = auditLogRepository;
        this.configRepository = configRepository;
        this.adminMapper = adminMapper;
    }

    // ── Dashboard / Analytics ────────────────────────────────────────────────
    
    @Transactional(readOnly = true)
    public AdministrationDtos.DashboardStats getDashboardStats() {
        long totalUsers = userRepository.count();
        long totalProperties = propertyRepository.count();
        
        long verifiedProperties = propertyRepository.countByStatus(PropertyStatus.VERIFIED);
        long pendingVerifications = verificationRepository.countByStatus(RequestStatus.PENDING) 
                + verificationRepository.countByStatus(RequestStatus.ASSIGNED) 
                + verificationRepository.countByStatus(RequestStatus.IN_PROGRESS);
        
        // Count active policies (status = ACTIVE)
        long activePolicies = entityManager.createQuery(
                "SELECT COUNT(p) FROM InsurancePolicy p WHERE p.deleted = false AND p.status = :status", Long.class)
                .setParameter("status", PolicyStatus.ACTIVE)
                .getSingleResult();
        
        // Count pending claims (status = SUBMITTED or UNDER_REVIEW)
        long pendingClaims = entityManager.createQuery(
                "SELECT COUNT(c) FROM InsuranceClaim c WHERE c.deleted = false AND c.status IN (:statuses)", Long.class)
                .setParameter("statuses", List.of(ClaimStatus.SUBMITTED))
                .getSingleResult();

        BigDecimal totalPremiums = paymentRepository.sumCompletedByPurpose(PaymentPurpose.INSURANCE_PREMIUM);
        if (totalPremiums == null) totalPremiums = BigDecimal.ZERO;

        // Group counts by status/role
        Map<String, Long> userCountByRole = new HashMap<>();
        List<Object[]> userRoles = entityManager.createQuery(
                "SELECT r, COUNT(u) FROM User u JOIN u.roles r WHERE u.deleted = false GROUP BY r", Object[].class)
                .getResultList();
        for (Object[] row : userRoles) {
            userCountByRole.put(row[0].toString(), (Long) row[1]);
        }

        Map<String, Long> propertyCountByStatus = new HashMap<>();
        List<Object[]> propStatus = entityManager.createQuery(
                "SELECT p.status, COUNT(p) FROM Property p WHERE p.deleted = false GROUP BY p.status", Object[].class)
                .getResultList();
        for (Object[] row : propStatus) {
            propertyCountByStatus.put(row[0].toString(), (Long) row[1]);
        }

        return new AdministrationDtos.DashboardStats(
                totalUsers, totalProperties, verifiedProperties, pendingVerifications,
                activePolicies, pendingClaims, totalPremiums, userCountByRole, propertyCountByStatus
        );
    }

    // ── Audit Logs ───────────────────────────────────────────────────────────

    public void logAction(String actorId, String actorEmail, String action,
                          String resource, String resourceId, String details, String ipAddress) {
        AuditLog logEntry = AuditLog.record(actorId, actorEmail, action, resource, resourceId, details, ipAddress);
        auditLogRepository.save(logEntry);
        log.info("[AUDIT] actor={} action={} resource={} resourceId={}", actorEmail, action, resource, resourceId);
    }

    @Transactional(readOnly = true)
    public PagedResponse<AdministrationDtos.AuditLogResponse> searchAuditLogs(
            String actorEmail, String action, String resource, int page, int size) {
        
        Pageable pageable = PageRequest.of(page, size, Sort.by("timestamp").descending());
        Page<AdministrationDtos.AuditLogResponse> result = auditLogRepository
                .searchLogs(actorEmail, action, resource, pageable)
                .map(adminMapper::toResponse);
        return PagedResponse.from(result);
    }

    // ── Platform Dynamic Configurations ──────────────────────────────────────

    @Cacheable(value = "platformConfigs", key = "#key")
    @Transactional(readOnly = true)
    public String getConfigValue(String key, String defaultValue) {
        return configRepository.findByConfigKey(key)
                .map(PlatformConfig::getConfigValue)
                .orElse(defaultValue);
    }

    @Transactional(readOnly = true)
    public int getConfigValueInt(String key, int defaultValue) {
        String val = getConfigValue(key, String.valueOf(defaultValue));
        try {
            return Integer.parseInt(val);
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    @Transactional(readOnly = true)
    public List<AdministrationDtos.PlatformConfigResponse> getAllConfigs() {
        return configRepository.findAll().stream()
                .map(adminMapper::toResponse)
                .toList();
    }

    @CacheEvict(value = "platformConfigs", key = "#key")
    public AdministrationDtos.PlatformConfigResponse updateConfig(String key, String newValue,
                                                                   String actorId, String actorEmail, String ipAddress) {
        PlatformConfig config = configRepository.findByConfigKey(key)
                .orElseThrow(() -> new ResourceNotFoundException("PlatformConfig", key));
        
        String oldValue = config.getConfigValue();
        config.updateValue(newValue);
        config = configRepository.save(config);

        logAction(
                actorId, actorEmail, "UPDATE_CONFIG", "PlatformConfig", key,
                String.format("Updated key '%s' from '%s' to '%s'", key, oldValue, newValue),
                ipAddress
        );

        return adminMapper.toResponse(config);
    }

    @CacheEvict(value = "platformConfigs", allEntries = true)
    public void createDefaultConfigsIfMissing() {
        createConfigIfMissing("mpva.trust-score.weights.government-registry", "30", "Weight for government registry check", "TRUST_SCORE");
        createConfigIfMissing("mpva.trust-score.weights.legal-review", "25", "Weight for legal review check", "TRUST_SCORE");
        createConfigIfMissing("mpva.trust-score.weights.site-survey", "20", "Weight for site survey check", "TRUST_SCORE");
        createConfigIfMissing("mpva.trust-score.weights.document-completeness", "15", "Weight for document completeness check", "TRUST_SCORE");
        createConfigIfMissing("mpva.trust-score.weights.owner-history", "10", "Weight for owner history check", "TRUST_SCORE");
        
        createConfigIfMissing("mpva.verification.sla.standard-hours", "72", "Standard verification SLA in hours", "VERIFICATION");
        createConfigIfMissing("mpva.verification.sla.express-hours", "24", "Express verification SLA in hours", "VERIFICATION");
        createConfigIfMissing("mpva.verification.sla.urgent-hours", "8", "Urgent verification SLA in hours", "VERIFICATION");

        createConfigIfMissing("mpva.payments.verification-fee-ngn", "15000", "Standard property verification fee in NGN", "PAYMENTS");
        createConfigIfMissing("mpva.payments.express-verification-fee-ngn", "35000", "Express property verification fee in NGN", "PAYMENTS");
        createConfigIfMissing("mpva.payments.payment-timeout-minutes", "30", "Minutes before payment checkout expires", "PAYMENTS");
    }

    private void createConfigIfMissing(String key, String value, String desc, String category) {
        if (configRepository.findByConfigKey(key).isEmpty()) {
            PlatformConfig c = PlatformConfig.create(key, value, desc, category);
            configRepository.save(c);
            log.info("[CONFIG] Created default configuration parameter: {} = {}", key, value);
        }
    }
}
