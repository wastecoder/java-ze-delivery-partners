package com.wastecoder.partners.adapter.web.dto.response;

import com.wastecoder.partners.domain.geo.Point;

import java.util.List;

public record PointResponse(

        String type,

        List<Double> coordinates

) {

    public static PointResponse from(Point point) {
        return new PointResponse("Point", List.of(point.longitude(), point.latitude()));
    }
}
