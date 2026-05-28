package com.wastecoder.partners.adapter.web;

import com.wastecoder.partners.domain.exception.DocumentAlreadyRegisteredException;
import com.wastecoder.partners.domain.exception.DomainException;
import com.wastecoder.partners.domain.exception.InvalidDomainValueException;
import com.wastecoder.partners.domain.exception.InvalidGeometryException;
import com.wastecoder.partners.domain.exception.NoPartnerCoversPointException;
import com.wastecoder.partners.domain.exception.PartnerNotFoundException;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ProblemDetail;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.util.List;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);
    private static final String GENERIC_INTERNAL_ERROR_DETAIL = "An unexpected error occurred";

    private final String baseUri;

    public GlobalExceptionHandler(@Value("${problem-details.base-uri}") String baseUri) {
        this.baseUri = baseUri;
    }

    @ExceptionHandler(DocumentAlreadyRegisteredException.class)
    public ProblemDetail handleDocumentAlreadyRegistered(DocumentAlreadyRegisteredException ex) {
        log.warn("Document already registered: {}", ex.document());
        ProblemDetail problem = problem(ProblemType.DOCUMENT_ALREADY_REGISTERED, ex.getMessage());
        problem.setProperty("document", ex.document());
        return problem;
    }

    @ExceptionHandler(PartnerNotFoundException.class)
    public ProblemDetail handlePartnerNotFound(PartnerNotFoundException ex) {
        log.warn("Partner not found: {}", ex.partnerId());
        ProblemDetail problem = problem(ProblemType.PARTNER_NOT_FOUND, ex.getMessage());
        problem.setProperty("partnerId", ex.partnerId());
        return problem;
    }

    @ExceptionHandler(NoPartnerCoversPointException.class)
    public ProblemDetail handleNoPartnerCoversPoint(NoPartnerCoversPointException ex) {
        log.warn("No partner covers point lng={} lat={}", ex.longitude(), ex.latitude());
        ProblemDetail problem = problem(ProblemType.NO_PARTNER_COVERS_POINT, ex.getMessage());
        problem.setProperty("longitude", ex.longitude());
        problem.setProperty("latitude", ex.latitude());
        return problem;
    }

    @ExceptionHandler(InvalidGeometryException.class)
    public ProblemDetail handleInvalidGeometry(InvalidGeometryException ex) {
        log.warn("Invalid geometry: {}", ex.getMessage());
        return problem(ProblemType.INVALID_GEOMETRY, ex.getMessage());
    }

    @ExceptionHandler(InvalidDomainValueException.class)
    public ProblemDetail handleInvalidDomainValue(InvalidDomainValueException ex) {
        log.warn("Invalid domain value: {}", ex.getMessage());
        return problem(ProblemType.INVALID_DOMAIN_VALUE, ex.getMessage());
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ProblemDetail handleConstraintViolation(ConstraintViolationException ex) {
        List<Map<String, String>> errors = ex.getConstraintViolations().stream()
                .map(this::toFieldError)
                .toList();
        log.warn("Bean Validation failed in use case: {} violation(s)", errors.size());
        ProblemDetail problem = problem(
                ProblemType.VALIDATION_FAILED,
                "Validation failed: " + errors.size() + " error(s)");
        problem.setProperty("errors", errors);
        return problem;
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail handleMethodArgumentNotValid(MethodArgumentNotValidException ex) {
        List<Map<String, String>> errors = ex.getBindingResult().getFieldErrors().stream()
                .map(this::toFieldError)
                .toList();
        log.warn("Request body validation failed: {} violation(s)", errors.size());
        ProblemDetail problem = problem(
                ProblemType.VALIDATION_FAILED,
                "Validation failed: " + errors.size() + " error(s)");
        problem.setProperty("errors", errors);
        return problem;
    }

    @ExceptionHandler(DomainException.class)
    public ProblemDetail handleDomainException(DomainException ex) {
        log.warn("Unhandled domain exception ({}): {}", ex.getClass().getSimpleName(), ex.getMessage());
        return problem(ProblemType.DOMAIN_ERROR, ex.getMessage());
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ProblemDetail handleMethodArgumentTypeMismatch(MethodArgumentTypeMismatchException ex) {
        log.warn("Invalid request parameter '{}': {}", ex.getName(), ex.getMessage());
        ProblemDetail problem = problem(ProblemType.INVALID_REQUEST_PARAMETER, ex.getMessage());
        problem.setProperty("parameter", ex.getName());
        return problem;
    }

    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ProblemDetail handleMissingServletRequestParameter(MissingServletRequestParameterException ex) {
        log.warn("Missing request parameter '{}'", ex.getParameterName());
        ProblemDetail problem = problem(ProblemType.MISSING_REQUEST_PARAMETER, ex.getMessage());
        problem.setProperty("parameter", ex.getParameterName());
        return problem;
    }

    @ExceptionHandler(Exception.class)
    public ProblemDetail handleUnexpected(Exception ex) {
        log.error("Unhandled exception", ex);
        return problem(ProblemType.INTERNAL_SERVER_ERROR, GENERIC_INTERNAL_ERROR_DETAIL);
    }

    private ProblemDetail problem(ProblemType type, String detail) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(type.status(), detail);
        problem.setType(type.toUri(baseUri));
        problem.setTitle(type.title());
        return problem;
    }

    private Map<String, String> toFieldError(ConstraintViolation<?> violation) {
        return Map.of(
                "field", violation.getPropertyPath().toString(),
                "message", violation.getMessage());
    }

    private Map<String, String> toFieldError(FieldError fieldError) {
        return Map.of(
                "field", fieldError.getField(),
                "message", fieldError.getDefaultMessage() == null ? "" : fieldError.getDefaultMessage());
    }
}
