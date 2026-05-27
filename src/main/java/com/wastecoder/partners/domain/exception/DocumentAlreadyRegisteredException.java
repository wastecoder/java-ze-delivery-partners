package com.wastecoder.partners.domain.exception;

public class DocumentAlreadyRegisteredException extends DomainException {

    private final String document;

    public DocumentAlreadyRegisteredException(String document, Throwable cause) {
        super("Document '" + document + "' is already registered", cause);
        this.document = document;
    }

    public String document() {
        return document;
    }
}
