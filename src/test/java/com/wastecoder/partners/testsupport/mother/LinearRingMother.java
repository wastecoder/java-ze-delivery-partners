package com.wastecoder.partners.testsupport.mother;

import com.wastecoder.partners.domain.geo.LinearRing;
import com.wastecoder.partners.domain.geo.Point;

import java.util.List;

public final class LinearRingMother {

    private LinearRingMother() {
    }

    public static LinearRing aValidRing() {
        return new LinearRing(List.of(
                new Point(30, 20),
                new Point(45, 40),
                new Point(10, 40),
                new Point(30, 20)
        ));
    }

    public static LinearRing aSquareRingAround(double centerLng, double centerLat, double halfSide) {
        double west = centerLng - halfSide;
        double east = centerLng + halfSide;
        double south = centerLat - halfSide;
        double north = centerLat + halfSide;
        return new LinearRing(List.of(
                new Point(west, south),
                new Point(east, south),
                new Point(east, north),
                new Point(west, north),
                new Point(west, south)
        ));
    }
}
