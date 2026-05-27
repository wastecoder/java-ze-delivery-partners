package com.wastecoder.partners.adapter.persistence;

import com.wastecoder.partners.domain.Document;
import com.wastecoder.partners.domain.Partner;
import com.wastecoder.partners.domain.PartnerId;
import com.wastecoder.partners.domain.geo.LinearRing;
import com.wastecoder.partners.domain.geo.MultiPolygon;
import com.wastecoder.partners.domain.geo.Point;
import com.wastecoder.partners.domain.geo.Polygon;
import org.springframework.data.mongodb.core.geo.GeoJsonLineString;
import org.springframework.data.mongodb.core.geo.GeoJsonMultiPolygon;
import org.springframework.data.mongodb.core.geo.GeoJsonPoint;
import org.springframework.data.mongodb.core.geo.GeoJsonPolygon;

import java.util.ArrayList;
import java.util.List;

public final class PartnerDocumentMapper {

    private PartnerDocumentMapper() { }

    public static PartnerDocument fromDomainToDocument(Partner partner) {
        return PartnerDocument.builder()
                .id(partner.id().value())
                .tradingName(partner.tradingName())
                .ownerName(partner.ownerName())
                .document(partner.document().value())
                .coverageArea(toGeoJsonMultiPolygon(partner.coverageArea()))
                .address(toGeoJsonPoint(partner.address()))
                .build();
    }

    public static Partner fromDocumentToDomain(PartnerDocument document) {
        return new Partner(
                new PartnerId(document.getId()),
                document.getTradingName(),
                document.getOwnerName(),
                new Document(document.getDocument()),
                toDomainMultiPolygon(document.getCoverageArea()),
                toDomainPoint(document.getAddress())
        );
    }

    // Domain -> GeoJSON

    private static GeoJsonPoint toGeoJsonPoint(Point point) {
        return new GeoJsonPoint(point.longitude(), point.latitude());
    }

    private static GeoJsonMultiPolygon toGeoJsonMultiPolygon(MultiPolygon multiPolygon) {
        List<GeoJsonPolygon> polygons = multiPolygon.polygons().stream()
                .map(PartnerDocumentMapper::toGeoJsonPolygon)
                .toList();
        return new GeoJsonMultiPolygon(polygons);
    }

    private static GeoJsonPolygon toGeoJsonPolygon(Polygon polygon) {
        List<LinearRing> rings = polygon.rings();
        GeoJsonPolygon geoPolygon = new GeoJsonPolygon(toSpringPoints(rings.get(0).points()));
        for (int i = 1; i < rings.size(); i++) {
            geoPolygon = geoPolygon.withInnerRing(toSpringPoints(rings.get(i).points()));
        }
        return geoPolygon;
    }

    private static List<org.springframework.data.geo.Point> toSpringPoints(List<Point> points) {
        List<org.springframework.data.geo.Point> springPoints = new ArrayList<>(points.size());
        for (Point p : points) {
            springPoints.add(new org.springframework.data.geo.Point(p.longitude(), p.latitude()));
        }
        return springPoints;
    }

    // GeoJSON -> Domain

    private static Point toDomainPoint(GeoJsonPoint geoPoint) {
        return new Point(geoPoint.getX(), geoPoint.getY());
    }

    private static MultiPolygon toDomainMultiPolygon(GeoJsonMultiPolygon geoMultiPolygon) {
        List<Polygon> polygons = geoMultiPolygon.getCoordinates().stream()
                .map(PartnerDocumentMapper::toDomainPolygon)
                .toList();
        return new MultiPolygon(polygons);
    }

    private static Polygon toDomainPolygon(GeoJsonPolygon geoPolygon) {
        List<LinearRing> domainRings = geoPolygon.getCoordinates().stream()
                .map(PartnerDocumentMapper::toDomainLinearRing)
                .toList();
        return new Polygon(domainRings);
    }

    private static LinearRing toDomainLinearRing(GeoJsonLineString geoLineString) {
        List<Point> domainPoints = geoLineString.getCoordinates().stream()
                .map(sp -> new Point(sp.getX(), sp.getY()))
                .toList();
        return new LinearRing(domainPoints);
    }
}
