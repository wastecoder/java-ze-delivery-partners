package com.wastecoder.partners.testsupport.mother;

import com.wastecoder.partners.domain.geo.Polygon;

import java.util.List;

public final class PolygonMother {

    private PolygonMother() {
    }

    public static Polygon aValidPolygon() {
        return new Polygon(List.of(LinearRingMother.aValidRing()));
    }
}
