package com.wastecoder.partners.testsupport.mother;

import com.wastecoder.partners.domain.Document;
import com.wastecoder.partners.domain.Partner;
import com.wastecoder.partners.domain.PartnerId;

public final class PartnerMother {

    public static final String DEFAULT_TRADING_NAME = "Adega da Cerveja - Pinheiros";
    public static final String DEFAULT_OWNER_NAME = "Zé da Silva";
    public static final String OTHER_ID_VALUE = "def-456";

    public static final String COVERING_ORIGIN_ID = "near-1";
    public static final String COVERING_ORIGIN_DOCUMENT = "00000000000001/0001";
    public static final String COVERING_ORIGIN_FAR_ID = "far-2";
    public static final String COVERING_ORIGIN_FAR_DOCUMENT = "00000000000002/0001";

    public static final double NEARBY_ADDRESS_LONGITUDE = 0.001;
    public static final double NEARBY_ADDRESS_LATITUDE = 0.001;
    public static final double FAR_ADDRESS_LONGITUDE = 0.05;
    public static final double FAR_ADDRESS_LATITUDE = 0.05;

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

    public static Partner aPartnerCoveringSquareAroundOrigin() {
        return new Partner(
                new PartnerId(COVERING_ORIGIN_ID),
                DEFAULT_TRADING_NAME,
                DEFAULT_OWNER_NAME,
                new Document(COVERING_ORIGIN_DOCUMENT),
                MultiPolygonMother.aSquareMultiPolygonAroundOrigin(),
                PointMother.aPointAt(MultiPolygonMother.ORIGIN, MultiPolygonMother.ORIGIN)
        );
    }

    public static Partner aPartnerCoveringOriginWithNearbyAddress() {
        return new Partner(
                new PartnerId(COVERING_ORIGIN_ID),
                DEFAULT_TRADING_NAME,
                DEFAULT_OWNER_NAME,
                new Document(COVERING_ORIGIN_DOCUMENT),
                MultiPolygonMother.aSquareMultiPolygonAroundOrigin(),
                PointMother.aPointAt(NEARBY_ADDRESS_LONGITUDE, NEARBY_ADDRESS_LATITUDE)
        );
    }

    public static Partner aPartnerCoveringOriginWithFarAddress() {
        return new Partner(
                new PartnerId(COVERING_ORIGIN_FAR_ID),
                DEFAULT_TRADING_NAME,
                DEFAULT_OWNER_NAME,
                new Document(COVERING_ORIGIN_FAR_DOCUMENT),
                MultiPolygonMother.aSquareMultiPolygonAroundOrigin(),
                PointMother.aPointAt(FAR_ADDRESS_LONGITUDE, FAR_ADDRESS_LATITUDE)
        );
    }
}
