package com.mpva.insurance.domain.aggregate;

import com.mpva.insurance.domain.event.InsurancePurchasedEvent;
import com.mpva.insurance.domain.event.QuoteGeneratedEvent;
import com.mpva.shared.domain.AggregateRoot;
import com.mpva.shared.exception.BusinessRuleViolationException;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import com.mpva.property.domain.aggregate.Property;
import com.mpva.claims.domain.aggregate.InsuranceClaim;
import com.mpva.user.domain.aggregate.Buyer;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Getter
@Setter
@Entity
@Table(name = "insurance_policies", indexes = {
        @Index(name = "idx_ip_property_id", columnList = "property_id"),
        @Index(name = "idx_ip_owner_id", columnList = "owner_id"),
        @Index(name = "idx_ip_policy_number", columnList = "policy_number", unique = true),
        @Index(name = "idx_ip_status", columnList = "status"),
        @Index(name = "idx_ip_expiry", columnList = "expiry_date")
})
public class InsurancePolicy extends AggregateRoot {

    @Column(name = "policy_number", nullable = false, unique = true, length = 30)
    private String policyNumber;

    @Column(name = "property_id", nullable = false, length = 36)
    private String propertyId;

    @OneToOne
    @JoinColumn(name = "property_id", insertable = false, updatable = false)
    private Property property;

    @OneToMany(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JoinColumn(name = "policy_id")
    private List<InsuranceClaim> claims = new ArrayList<>();

    @Column(name = "owner_id", nullable = false, length = 36)
    private String ownerId;

    @Column(name = "buyer_id", length = 36)
    private String buyerId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "buyer_id", insertable = false, updatable = false)
    private Buyer buyer;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 25)
    private PolicyStatus status;

    @Column(name = "property_value", nullable = false, precision = 19, scale = 2)
    private BigDecimal propertyValue;

    @Column(name = "coverage_amount", nullable = false, precision = 19, scale = 2)
    private BigDecimal coverageAmount;

    @Column(name = "annual_premium", nullable = false, precision = 19, scale = 2)
    private BigDecimal annualPremium;

    @Column(name = "annual_premium", insertable = false, updatable = false)
    private Float premium;

    @Column(name = "coverage_percentage", nullable = false)
    private int coveragePercentage;

    @Column(name = "risk_classification", length = 20)
    private String riskClassification;

    @Column(name = "trust_score", nullable = false)
    private int trustScore;

    @Column(name = "start_date")
    private LocalDate startDate;

    @Column(name = "expiry_date")
    private LocalDate expiryDate;

    @Column(name = "quote_valid_until")
    private Instant quoteValidUntil;

    @Column(name = "certificate_key", length = 500)
    private String certificateKey;

    @Column(name = "payment_reference", length = 100)
    private String paymentReference;

    protected InsurancePolicy() {}

    public static InsurancePolicy generateQuote(String propertyId, String ownerId,
                                                 BigDecimal propertyValue, int trustScore,
                                                 String riskClassification, int coveragePercentage,
                                                 BigDecimal annualPremium, int quoteValidityDays) {
        InsurancePolicy policy = new InsurancePolicy();
        policy.policyNumber = generatePolicyNumber();
        policy.propertyId = propertyId;
        policy.ownerId = ownerId;
        policy.status = PolicyStatus.QUOTE_GENERATED;
        policy.propertyValue = propertyValue;
        policy.coverageAmount = propertyValue.multiply(BigDecimal.valueOf(coveragePercentage)).divide(BigDecimal.valueOf(100));
        policy.annualPremium = annualPremium;
        policy.coveragePercentage = coveragePercentage;
        policy.riskClassification = riskClassification;
        policy.trustScore = trustScore;
        policy.quoteValidUntil = Instant.now().plusSeconds(quoteValidityDays * 86400L);

        policy.registerEvent(new QuoteGeneratedEvent(policy.getId(), policy.policyNumber, propertyId, ownerId, annualPremium));
        return policy;
    }

    public void activate(String paymentReference) {
        if (status != PolicyStatus.QUOTE_GENERATED && status != PolicyStatus.PENDING_PAYMENT) {
            throw new BusinessRuleViolationException("Policy can only be activated from QUOTE_GENERATED or PENDING_PAYMENT status");
        }
        if (quoteValidUntil != null && Instant.now().isAfter(quoteValidUntil)) {
            throw new BusinessRuleViolationException("Insurance quote has expired. Please generate a new quote.");
        }
        this.paymentReference = paymentReference;
        this.status = PolicyStatus.ACTIVE;
        this.startDate = LocalDate.now();
        this.expiryDate = LocalDate.now().plusYears(1);

        registerEvent(new InsurancePurchasedEvent(getId(), policyNumber, propertyId, ownerId, coverageAmount));
    }

    public void expire() {
        if (status == PolicyStatus.ACTIVE) {
            this.status = PolicyStatus.EXPIRED;
        }
    }

    public void cancel(String reason) {
        if (status == PolicyStatus.EXPIRED || status == PolicyStatus.CLAIMED) {
            throw new BusinessRuleViolationException("Cannot cancel an expired or claimed policy");
        }
        this.status = PolicyStatus.CANCELLED;
    }

    public void attachCertificate(String certificateKey) {
        this.certificateKey = certificateKey;
    }

    public void purchase() {
        this.status = PolicyStatus.ACTIVE;
        this.startDate = LocalDate.now();
        this.expiryDate = LocalDate.now().plusYears(1);
    }

    public void renew() {
        this.status = PolicyStatus.ACTIVE;
        if (this.expiryDate != null) {
            this.expiryDate = this.expiryDate.plusYears(1);
        } else {
            this.expiryDate = LocalDate.now().plusYears(1);
        }
    }

    public boolean isActive() {
        return status == PolicyStatus.ACTIVE && (expiryDate == null || !LocalDate.now().isAfter(expiryDate));
    }

    private static String generatePolicyNumber() {
        return "MPVA-INS-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }
}
