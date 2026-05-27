package com.wastecoder.partners.testsupport.mother;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;

public final class CreatePartnerRequestPayloadMother {

    private CreatePartnerRequestPayloadMother() {
    }

    public static ObjectNode aValidPayload(ObjectMapper mapper) {
        ObjectNode payload = mapper.createObjectNode();
        payload.put("tradingName", PartnerMother.DEFAULT_TRADING_NAME);
        payload.put("ownerName", PartnerMother.DEFAULT_OWNER_NAME);
        payload.put("document", DocumentMother.DEFAULT_VALUE);

        ObjectNode coverageArea = mapper.createObjectNode();
        coverageArea.put("type", "MultiPolygon");
        coverageArea.set("coordinates", aValidMultiPolygonCoordinates(mapper));
        payload.set("coverageArea", coverageArea);

        ObjectNode address = mapper.createObjectNode();
        address.put("type", "Point");
        ArrayNode addressCoords = mapper.createArrayNode();
        addressCoords.add(PointMother.DEFAULT_LONGITUDE);
        addressCoords.add(PointMother.DEFAULT_LATITUDE);
        address.set("coordinates", addressCoords);
        payload.set("address", address);

        return payload;
    }

    public static ArrayNode aValidMultiPolygonCoordinates(ObjectMapper mapper) {
        ArrayNode multiPolygon = mapper.createArrayNode();
        ArrayNode polygon = mapper.createArrayNode();
        ArrayNode ring = mapper.createArrayNode();
        ring.add(pointNode(mapper, 30, 20));
        ring.add(pointNode(mapper, 45, 40));
        ring.add(pointNode(mapper, 10, 40));
        ring.add(pointNode(mapper, 30, 20));
        polygon.add(ring);
        multiPolygon.add(polygon);
        return multiPolygon;
    }

    private static ArrayNode pointNode(ObjectMapper mapper, double longitude, double latitude) {
        ArrayNode p = mapper.createArrayNode();
        p.add(longitude);
        p.add(latitude);
        return p;
    }
}
