package com.wastecoder.partners.testsupport.mother;

import com.wastecoder.partners.domain.geo.MultiPolygon;

import java.util.List;

public final class MultiPolygonMother {

    private MultiPolygonMother() {
    }

    public static MultiPolygon aValidMultiPolygon() {
        return new MultiPolygon(List.of(PolygonMother.aValidPolygon()));
    }
}
