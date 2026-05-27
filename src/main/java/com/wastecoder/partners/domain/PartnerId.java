package com.wastecoder.partners.domain;

import com.wastecoder.partners.domain.exception.InvalidDomainValueException;

public record PartnerId(String value) {

    public PartnerId {
        if (value == null || value.isBlank()) {
            throw new InvalidDomainValueException("PartnerId value must not be blank");
        }
    }
}
