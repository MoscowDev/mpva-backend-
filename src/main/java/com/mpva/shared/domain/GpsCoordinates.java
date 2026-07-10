package com.mpva.shared.domain;

import com.mpva.shared.exception.BusinessRuleViolationException;

public final class GpsCoordinates extends ValueObject {

    private final double latitude;
    private final double longitude;

    private GpsCoordinates(double latitude, double longitude) {
        if (latitude < -90 || latitude > 90) {
            throw new BusinessRuleViolationException("Latitude must be between -90 and 90, got: " + latitude);
        }
        if (longitude < -180 || longitude > 180) {
            throw new BusinessRuleViolationException("Longitude must be between -180 and 180, got: " + longitude);
        }
        this.latitude = latitude;
        this.longitude = longitude;
    }

    public static GpsCoordinates of(double latitude, double longitude) {
        return new GpsCoordinates(latitude, longitude);
    }

    public double getLatitude() {
        return latitude;
    }

    public double getLongitude() {
        return longitude;
    }

    public double distanceToKm(GpsCoordinates other) {
        final int EARTH_RADIUS_KM = 6371;
        double latDistance = Math.toRadians(other.latitude - this.latitude);
        double lonDistance = Math.toRadians(other.longitude - this.longitude);
        double a = Math.sin(latDistance / 2) * Math.sin(latDistance / 2)
                + Math.cos(Math.toRadians(this.latitude)) * Math.cos(Math.toRadians(other.latitude))
                * Math.sin(lonDistance / 2) * Math.sin(lonDistance / 2);
        return EARTH_RADIUS_KM * 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
    }

    @Override
    protected Object[] getEqualityComponents() {
        return new Object[]{latitude, longitude};
    }

    @Override
    public String toString() {
        return latitude + "," + longitude;
    }
}
