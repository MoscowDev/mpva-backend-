package com.mpva.property.domain.specification;

import com.mpva.property.domain.aggregate.Property;
import com.mpva.property.domain.aggregate.PropertyStatus;
import com.mpva.shared.domain.Specification;

public class InsuranceEligiblePropertySpecification implements Specification<Property> {

    private final int minimumTrustScore;

    public InsuranceEligiblePropertySpecification(int minimumTrustScore) {
        this.minimumTrustScore = minimumTrustScore;
    }

    @Override
    public boolean isSatisfiedBy(Property property) {
        return property.getStatus() == PropertyStatus.VERIFIED
                && property.getTrustScore() != null
                && property.getTrustScore() >= minimumTrustScore
                && !property.isDeleted();
    }
}
