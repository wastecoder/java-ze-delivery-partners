package com.wastecoder.partners.domain.geo;

import com.wastecoder.partners.domain.exception.InvalidGeometryException;

import java.util.List;
import java.util.Objects;

public record LinearRing(List<Point> points) {

    public LinearRing {
        Objects.requireNonNull(points, "points");
        if (points.size() < 4) {
            throw new InvalidGeometryException(
                    "linear ring must have at least 4 points, got " + points.size());
        }
        if (!points.get(0).equals(points.get(points.size() - 1))) {
            throw new InvalidGeometryException(
                    "linear ring must be closed: first point must equal last point");
        }
        points = List.copyOf(points);
    }
}
