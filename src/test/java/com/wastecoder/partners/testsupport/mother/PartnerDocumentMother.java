package com.wastecoder.partners.testsupport.mother;

import com.wastecoder.partners.adapter.persistence.PartnerDocument;
import com.wastecoder.partners.adapter.persistence.PartnerDocumentMapper;

public final class PartnerDocumentMother {

    private PartnerDocumentMother() {
    }

    public static PartnerDocument aValidPartnerDocument() {
        return PartnerDocumentMapper.fromDomainToDocument(PartnerMother.aValidPartner());
    }
}
