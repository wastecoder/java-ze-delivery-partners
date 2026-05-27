package com.wastecoder.partners.adapter.seed;

import com.wastecoder.partners.adapter.seed.dto.SampleMultiPolygonJson;
import com.wastecoder.partners.adapter.seed.dto.SamplePartnerJson;
import com.wastecoder.partners.adapter.seed.dto.SamplePointJson;
import com.wastecoder.partners.domain.Document;
import com.wastecoder.partners.domain.Partner;
import com.wastecoder.partners.domain.PartnerId;
import com.wastecoder.partners.domain.exception.InvalidGeometryException;
import com.wastecoder.partners.domain.geo.LinearRing;
import com.wastecoder.partners.domain.geo.MultiPolygon;
import com.wastecoder.partners.domain.geo.Point;
import com.wastecoder.partners.domain.geo.Polygon;

import java.util.List;

public final class SamplePartnerJsonMapper {

    private SamplePartnerJsonMapper() {
    }

    public static Partner toPartner(SamplePartnerJson json) {
        return new Partner(
                new PartnerId(json.id()),
                json.tradingName(),
                json.ownerName(),
                new Document(json.document()),
                toMultiPolygon(json.coverageArea()),
                toPoint(json.address())
        );
    }

    private static MultiPolygon toMultiPolygon(SampleMultiPolygonJson raw) {
        if (raw == null || raw.coordinates() == null) {
            throw new InvalidGeometryException("coverageArea must not be null");
        }
        List<Polygon> polygons = raw.coordinates().stream()
                .map(SamplePartnerJsonMapper::toPolygon)
                .toList();
        return new MultiPolygon(polygons);
    }

    private static Polygon toPolygon(List<List<List<Double>>> raw) {
        List<LinearRing> rings = raw.stream()
                .map(SamplePartnerJsonMapper::toLinearRing)
                .toList();
        return new Polygon(rings);
    }

    private static LinearRing toLinearRing(List<List<Double>> raw) {
        List<Point> points = raw.stream()
                .map(SamplePartnerJsonMapper::toCoordinate)
                .toList();
        return new LinearRing(points);
    }

    private static Point toPoint(SamplePointJson raw) {
        if (raw == null) {
            throw new InvalidGeometryException("address must not be null");
        }
        return toCoordinate(raw.coordinates());
    }

    private static Point toCoordinate(List<Double> raw) {
        if (raw == null || raw.size() != 2) {
            throw new InvalidGeometryException(
                    "each coordinate pair must contain exactly [longitude, latitude]");
        }
        return new Point(raw.get(0), raw.get(1));
    }
}
