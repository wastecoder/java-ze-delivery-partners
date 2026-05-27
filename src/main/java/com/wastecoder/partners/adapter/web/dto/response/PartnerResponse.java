package com.wastecoder.partners.adapter.web.dto.response;

import com.wastecoder.partners.domain.Partner;

public record PartnerResponse(

        String id,

        String tradingName,

        String ownerName,

        String document,

        MultiPolygonResponse coverageArea,

        PointResponse address

) {

    public static PartnerResponse from(Partner partner) {
        return new PartnerResponse(
                partner.id().value(),
                partner.tradingName(),
                partner.ownerName(),
                partner.document().value(),
                MultiPolygonResponse.from(partner.coverageArea()),
                PointResponse.from(partner.address())
        );
    }
}
