package com.wastecoder.partners.testsupport.mother;

import com.wastecoder.partners.domain.Partner;
import com.wastecoder.partners.domain.PartnerId;

public final class PartnerMother {

    public static final String DEFAULT_TRADING_NAME = "Adega da Cerveja - Pinheiros";
    public static final String DEFAULT_OWNER_NAME = "Zé da Silva";
    public static final String OTHER_ID_VALUE = "def-456";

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

    public static Partner aPartnerWithOtherIdAndSameDocument() {
        return new Partner(
                new PartnerId(OTHER_ID_VALUE),
                DEFAULT_TRADING_NAME,
                DEFAULT_OWNER_NAME,
                DocumentMother.aValidDocument(),
                MultiPolygonMother.aValidMultiPolygon(),
                PointMother.aValidPoint()
        );
    }
}
