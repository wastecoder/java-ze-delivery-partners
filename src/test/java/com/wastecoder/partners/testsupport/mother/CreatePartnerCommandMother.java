package com.wastecoder.partners.testsupport.mother;

import com.wastecoder.partners.application.viewmodel.CreatePartnerCommand;

public final class CreatePartnerCommandMother {

    private CreatePartnerCommandMother() {
    }

    public static CreatePartnerCommand aValidCommand() {
        return new CreatePartnerCommand(
                PartnerMother.DEFAULT_TRADING_NAME,
                PartnerMother.DEFAULT_OWNER_NAME,
                DocumentMother.aValidDocument(),
                MultiPolygonMother.aValidMultiPolygon(),
                PointMother.aValidPoint()
        );
    }

    public static CreatePartnerCommand aCommandWithBlankTradingName() {
        return new CreatePartnerCommand(
                "   ",
                PartnerMother.DEFAULT_OWNER_NAME,
                DocumentMother.aValidDocument(),
                MultiPolygonMother.aValidMultiPolygon(),
                PointMother.aValidPoint()
        );
    }

    public static CreatePartnerCommand aCommandWithBlankOwnerName() {
        return new CreatePartnerCommand(
                PartnerMother.DEFAULT_TRADING_NAME,
                "   ",
                DocumentMother.aValidDocument(),
                MultiPolygonMother.aValidMultiPolygon(),
                PointMother.aValidPoint()
        );
    }

    public static CreatePartnerCommand aCommandWithNullDocument() {
        return new CreatePartnerCommand(
                PartnerMother.DEFAULT_TRADING_NAME,
                PartnerMother.DEFAULT_OWNER_NAME,
                null,
                MultiPolygonMother.aValidMultiPolygon(),
                PointMother.aValidPoint()
        );
    }
}
