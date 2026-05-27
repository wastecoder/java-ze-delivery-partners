package com.wastecoder.partners.testsupport.mother;

import com.wastecoder.partners.domain.Document;

public final class DocumentMother {

    public static final String DEFAULT_VALUE = "1432132123891/0001";

    private DocumentMother() {
    }

    public static Document aValidDocument() {
        return new Document(DEFAULT_VALUE);
    }
}
