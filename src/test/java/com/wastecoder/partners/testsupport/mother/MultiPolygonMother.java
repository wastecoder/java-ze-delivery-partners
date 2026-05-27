package com.wastecoder.partners.testsupport.mother;

import com.wastecoder.partners.domain.geo.MultiPolygon;

import java.util.List;

public final class MultiPolygonMother {

    public static final double ORIGIN = 0.0;
    public static final double DEFAULT_HALF_SIDE = 1.0;

    private MultiPolygonMother() {
    }

    public static MultiPolygon aValidMultiPolygon() {
        return new MultiPolygon(List.of(PolygonMother.aValidPolygon()));
    }

    public static MultiPolygon aSquareMultiPolygonAround(double centerLng, double centerLat, double halfSide) {
        return new MultiPolygon(List.of(PolygonMother.aSquarePolygonAround(centerLng, centerLat, halfSide)));
    }

    public static MultiPolygon aSquareMultiPolygonAroundOrigin() {
        return aSquareMultiPolygonAround(ORIGIN, ORIGIN, DEFAULT_HALF_SIDE);
    }
}
