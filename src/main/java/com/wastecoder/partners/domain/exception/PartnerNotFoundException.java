package com.wastecoder.partners.domain.exception;

public class PartnerNotFoundException extends DomainException {

    private final String partnerId;

    public PartnerNotFoundException(String partnerId) {
        super("Partner with id '" + partnerId + "' was not found");
        this.partnerId = partnerId;
    }

    public String partnerId() {
        return partnerId;
    }
}
