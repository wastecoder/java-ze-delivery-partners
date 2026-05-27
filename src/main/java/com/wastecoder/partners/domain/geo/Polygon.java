package com.wastecoder.partners.domain.geo;

import com.wastecoder.partners.domain.exception.InvalidGeometryException;

import java.util.List;
import java.util.Objects;

public record Polygon(List<LinearRing> rings) {

    public Polygon {
        Objects.requireNonNull(rings, "rings");
        if (rings.isEmpty()) {
            throw new InvalidGeometryException("polygon must have at least one ring");
        }
        rings = List.copyOf(rings);
    }
}
