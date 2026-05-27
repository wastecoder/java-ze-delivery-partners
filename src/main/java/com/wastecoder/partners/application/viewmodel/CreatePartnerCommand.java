package com.wastecoder.partners.application.viewmodel;

import com.wastecoder.partners.domain.Document;
import com.wastecoder.partners.domain.Partner;
import com.wastecoder.partners.domain.PartnerId;
import com.wastecoder.partners.domain.geo.MultiPolygon;
import com.wastecoder.partners.domain.geo.Point;

public record CreatePartnerCommand(
        String tradingName,
        String ownerName,
        Document document,
        MultiPolygon coverageArea,
        Point address
) {

    public Partner toPartner(PartnerId id) {
        return new Partner(id, tradingName, ownerName, document, coverageArea, address);
    }
}
