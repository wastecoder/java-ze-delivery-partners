package com.wastecoder.partners.adapter.web.dto.request;

import com.wastecoder.partners.domain.exception.InvalidGeometryException;
import com.wastecoder.partners.domain.geo.LinearRing;
import com.wastecoder.partners.domain.geo.MultiPolygon;
import com.wastecoder.partners.domain.geo.Point;
import com.wastecoder.partners.domain.geo.Polygon;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.util.List;

public record MultiPolygonRequest(

        @NotBlank(message = "type must not be blank")
        @Pattern(regexp = "^MultiPolygon$", message = "type must be 'MultiPolygon'")
        @Schema(example = "MultiPolygon")
        String type,

        @NotNull(message = "coordinates must not be null")
        @Size(min = 1, message = "coordinates must contain at least one polygon")
        @Schema(example = "[[[[30,20],[45,40],[10,40],[30,20]]]]")
        List<List<List<List<Double>>>> coordinates

) {

    public MultiPolygon toMultiPolygon() {
        List<Polygon> polygons = coordinates.stream()
                .map(MultiPolygonRequest::toPolygon)
                .toList();
        return new MultiPolygon(polygons);
    }

    private static Polygon toPolygon(List<List<List<Double>>> raw) {
        List<LinearRing> rings = raw.stream()
                .map(MultiPolygonRequest::toLinearRing)
                .toList();
        return new Polygon(rings);
    }

    private static LinearRing toLinearRing(List<List<Double>> raw) {
        List<Point> points = raw.stream()
                .map(MultiPolygonRequest::toPoint)
                .toList();
        return new LinearRing(points);
    }

    private static Point toPoint(List<Double> raw) {
        if (raw == null || raw.size() != 2) {
            throw new InvalidGeometryException(
                    "each coordinate pair must contain exactly [longitude, latitude]");
        }
        return new Point(raw.get(0), raw.get(1));
    }
}
