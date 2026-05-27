package com.wastecoder.partners.domain.geo;

import com.wastecoder.partners.domain.exception.InvalidGeometryException;

public record Point(double longitude, double latitude) {

    public Point {
        if (longitude < -180.0 || longitude > 180.0) {
            throw new InvalidGeometryException(
                    "longitude out of range [-180,180]: " + longitude);
        }
        if (latitude < -90.0 || latitude > 90.0) {
            throw new InvalidGeometryException(
                    "latitude out of range [-90,90]: " + latitude);
        }
    }
}
