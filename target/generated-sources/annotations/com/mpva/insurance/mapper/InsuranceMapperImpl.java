package com.mpva.insurance.mapper;

import com.mpva.insurance.application.dto.InsuranceDtos;
import com.mpva.insurance.domain.aggregate.InsurancePolicy;
import com.mpva.insurance.domain.aggregate.PolicyStatus;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-07-03T22:41:42+0100",
    comments = "version: 1.5.5.Final, compiler: javac, environment: Java 24.0.2 (Oracle Corporation)"
)
@Component
public class InsuranceMapperImpl implements InsuranceMapper {

    @Override
    public InsuranceDtos.InsurancePolicyResponse toResponse(InsurancePolicy policy) {
        if ( policy == null ) {
            return null;
        }

        String id = null;
        String policyNumber = null;
        String propertyId = null;
        String ownerId = null;
        String buyerId = null;
        PolicyStatus status = null;
        BigDecimal propertyValue = null;
        BigDecimal coverageAmount = null;
        BigDecimal annualPremium = null;
        int coveragePercentage = 0;
        String riskClassification = null;
        int trustScore = 0;
        LocalDate startDate = null;
        LocalDate expiryDate = null;
        Instant quoteValidUntil = null;
        String paymentReference = null;
        Instant createdAt = null;

        id = policy.getId();
        policyNumber = policy.getPolicyNumber();
        propertyId = policy.getPropertyId();
        ownerId = policy.getOwnerId();
        buyerId = policy.getBuyerId();
        status = policy.getStatus();
        propertyValue = policy.getPropertyValue();
        coverageAmount = policy.getCoverageAmount();
        annualPremium = policy.getAnnualPremium();
        coveragePercentage = policy.getCoveragePercentage();
        riskClassification = policy.getRiskClassification();
        trustScore = policy.getTrustScore();
        startDate = policy.getStartDate();
        expiryDate = policy.getExpiryDate();
        quoteValidUntil = policy.getQuoteValidUntil();
        paymentReference = policy.getPaymentReference();
        createdAt = policy.getCreatedAt();

        InsuranceDtos.InsurancePolicyResponse insurancePolicyResponse = new InsuranceDtos.InsurancePolicyResponse( id, policyNumber, propertyId, ownerId, buyerId, status, propertyValue, coverageAmount, annualPremium, coveragePercentage, riskClassification, trustScore, startDate, expiryDate, quoteValidUntil, paymentReference, createdAt );

        return insurancePolicyResponse;
    }
}
