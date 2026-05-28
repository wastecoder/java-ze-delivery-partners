package com.wastecoder.partners.adapter.web;

import org.springframework.http.HttpStatus;

import java.net.URI;

public enum ProblemType {

    DOCUMENT_ALREADY_REGISTERED("document-already-registered", "Document already registered", HttpStatus.CONFLICT),
    PARTNER_NOT_FOUND("partner-not-found", "Partner not found", HttpStatus.NOT_FOUND),
    NO_PARTNER_COVERS_POINT("no-partner-covers-point", "No partner covers point", HttpStatus.NOT_FOUND),
    INVALID_GEOMETRY("invalid-geometry", "Invalid geometry", HttpStatus.BAD_REQUEST),
    INVALID_DOMAIN_VALUE("invalid-domain-value", "Invalid domain value", HttpStatus.BAD_REQUEST),
    VALIDATION_FAILED("validation-failed", "Validation failed", HttpStatus.BAD_REQUEST),
    DOMAIN_ERROR("domain-error", "Domain error", HttpStatus.BAD_REQUEST),
    INVALID_REQUEST_PARAMETER("invalid-request-parameter", "Invalid request parameter", HttpStatus.BAD_REQUEST),
    MISSING_REQUEST_PARAMETER("missing-request-parameter", "Missing request parameter", HttpStatus.BAD_REQUEST),
    INTERNAL_SERVER_ERROR("internal-server-error", "Internal server error", HttpStatus.INTERNAL_SERVER_ERROR);

    private final String slug;
    private final String title;
    private final HttpStatus status;

    ProblemType(String slug, String title, HttpStatus status) {
        this.slug = slug;
        this.title = title;
        this.status = status;
    }

    public String slug() {
        return slug;
    }

    public String title() {
        return title;
    }

    public HttpStatus status() {
        return status;
    }

    public URI toUri(String baseUri) {
        String normalized = baseUri.endsWith("/") ? baseUri.substring(0, baseUri.length() - 1) : baseUri;
        return URI.create(normalized + "/" + slug);
    }
}
