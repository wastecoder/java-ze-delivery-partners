package com.wastecoder.partners.domain.exception;

public class NoPartnerCoversPointException extends DomainException {

    private final double longitude;
    private final double latitude;

    public NoPartnerCoversPointException(double longitude, double latitude) {
        super("No partner covers point [" + longitude + ", " + latitude + "]");
        this.longitude = longitude;
        this.latitude = latitude;
    }

    public double longitude() {
        return longitude;
    }

    public double latitude() {
        return latitude;
    }
}
