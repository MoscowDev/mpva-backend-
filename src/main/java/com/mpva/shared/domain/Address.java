package com.mpva.shared.domain;

import com.mpva.shared.exception.BusinessRuleViolationException;

public final class Address extends ValueObject {

    private final String streetAddress;
    private final String city;
    private final String localGovernmentArea;
    private final String state;
    private final String country;

    private Address(String streetAddress, String city, String localGovernmentArea, String state, String country) {
        if (streetAddress == null || streetAddress.isBlank()) throw new BusinessRuleViolationException("Street address is required");
        if (city == null || city.isBlank()) throw new BusinessRuleViolationException("City is required");
        if (state == null || state.isBlank()) throw new BusinessRuleViolationException("State is required");
        this.streetAddress = streetAddress.trim();
        this.city = city.trim();
        this.localGovernmentArea = localGovernmentArea != null ? localGovernmentArea.trim() : null;
        this.state = state.trim();
        this.country = country != null ? country.trim() : "Nigeria";
    }

    public static Address of(String streetAddress, String city, String lga, String state, String country) {
        return new Address(streetAddress, city, lga, state, country);
    }

    public static Address nigeria(String streetAddress, String city, String lga, String state) {
        return new Address(streetAddress, city, lga, state, "Nigeria");
    }

    public String getStreetAddress() { return streetAddress; }
    public String getCity() { return city; }
    public String getLocalGovernmentArea() { return localGovernmentArea; }
    public String getState() { return state; }
    public String getCountry() { return country; }

    @Override
    protected Object[] getEqualityComponents() {
        return new Object[]{streetAddress, city, localGovernmentArea, state, country};
    }

    @Override
    public String toString() {
        return String.join(", ", streetAddress, city,
                localGovernmentArea != null ? localGovernmentArea : "",
                state, country);
    }
}
