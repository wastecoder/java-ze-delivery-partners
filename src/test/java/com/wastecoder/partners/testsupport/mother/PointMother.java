package com.wastecoder.partners.testsupport.mother;

import com.wastecoder.partners.domain.geo.Point;

public final class PointMother {

    public static final double DEFAULT_LONGITUDE = -46.57421;
    public static final double DEFAULT_LATITUDE = -21.785741;

    private PointMother() {
    }

    public static Point aValidPoint() {
        return new Point(DEFAULT_LONGITUDE, DEFAULT_LATITUDE);
    }

    public static Point aPointAt(double longitude, double latitude) {
        return new Point(longitude, latitude);
    }
}
