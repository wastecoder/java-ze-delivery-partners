package com.wastecoder.partners.domain;

import com.wastecoder.partners.domain.exception.InvalidDomainValueException;

public record Document(String value) {

    public Document {
        if (value == null || value.isBlank()) {
            throw new InvalidDomainValueException("Document value must not be blank");
        }
    }
}
