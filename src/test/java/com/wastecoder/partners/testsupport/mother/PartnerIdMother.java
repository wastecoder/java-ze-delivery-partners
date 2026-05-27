package com.wastecoder.partners.testsupport.mother;

import com.wastecoder.partners.domain.PartnerId;

public final class PartnerIdMother {

    public static final String DEFAULT_VALUE = "abc-123";

    private PartnerIdMother() {
    }

    public static PartnerId aValidPartnerId() {
        return new PartnerId(DEFAULT_VALUE);
    }
}
