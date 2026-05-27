package com.wastecoder.partners.adapter.web.dto.response;

import com.wastecoder.partners.domain.geo.LinearRing;
import com.wastecoder.partners.domain.geo.MultiPolygon;
import com.wastecoder.partners.domain.geo.Polygon;

import java.util.List;

public record MultiPolygonResponse(

        String type,

        List<List<List<List<Double>>>> coordinates

) {

    public static MultiPolygonResponse from(MultiPolygon multiPolygon) {
        List<List<List<List<Double>>>> coords = multiPolygon.polygons().stream()
                .map(MultiPolygonResponse::polygonToList)
                .toList();
        return new MultiPolygonResponse("MultiPolygon", coords);
    }

    private static List<List<List<Double>>> polygonToList(Polygon polygon) {
        return polygon.rings().stream()
                .map(MultiPolygonResponse::ringToList)
                .toList();
    }

    private static List<List<Double>> ringToList(LinearRing ring) {
        return ring.points().stream()
                .map(p -> List.of(p.longitude(), p.latitude()))
                .toList();
    }
}
