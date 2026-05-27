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
}
