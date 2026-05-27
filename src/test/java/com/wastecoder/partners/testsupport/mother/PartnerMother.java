package com.wastecoder.partners.testsupport.mother;

import com.wastecoder.partners.domain.Partner;

public final class PartnerMother {

    public static final String DEFAULT_TRADING_NAME = "Adega da Cerveja - Pinheiros";
    public static final String DEFAULT_OWNER_NAME = "Zé da Silva";

    private PartnerMother() {
    }

    public static Partner aValidPartner() {
        return new Partner(
                PartnerIdMother.aValidPartnerId(),
                DEFAULT_TRADING_NAME,
                DEFAULT_OWNER_NAME,
                DocumentMother.aValidDocument(),
                MultiPolygonMother.aValidMultiPolygon(),
                PointMother.aValidPoint()
        );
    }
}
