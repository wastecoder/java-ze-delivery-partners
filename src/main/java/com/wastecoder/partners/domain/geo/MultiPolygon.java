package com.wastecoder.partners.domain.geo;

import com.wastecoder.partners.domain.exception.InvalidGeometryException;

import java.util.List;
import java.util.Objects;

public record MultiPolygon(List<Polygon> polygons) {

    public MultiPolygon {
        Objects.requireNonNull(polygons, "polygons");
        if (polygons.isEmpty()) {
            throw new InvalidGeometryException("multipolygon must have at least one polygon");
        }
        polygons = List.copyOf(polygons);
    }
}
