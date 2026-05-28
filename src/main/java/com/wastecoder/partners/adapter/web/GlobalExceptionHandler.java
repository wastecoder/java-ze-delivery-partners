package com.wastecoder.partners.adapter.web;

import com.wastecoder.partners.domain.exception.DocumentAlreadyRegisteredException;
import com.wastecoder.partners.domain.exception.InvalidGeometryException;
import com.wastecoder.partners.domain.exception.NoPartnerCoversPointException;
import com.wastecoder.partners.domain.exception.PartnerNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(DocumentAlreadyRegisteredException.class)
    public ProblemDetail handleDocumentAlreadyRegistered(DocumentAlreadyRegisteredException ex) {
        log.warn("Document already registered: {}", ex.document());
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, ex.getMessage());
        problem.setTitle("Document already registered");
        problem.setProperty("document", ex.document());
        return problem;
    }

    @ExceptionHandler(PartnerNotFoundException.class)
    public ProblemDetail handlePartnerNotFound(PartnerNotFoundException ex) {
        log.warn("Partner not found: {}", ex.partnerId());
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
        problem.setTitle("Partner not found");
        problem.setProperty("partnerId", ex.partnerId());
        return problem;
    }

    @ExceptionHandler(NoPartnerCoversPointException.class)
    public ProblemDetail handleNoPartnerCoversPoint(NoPartnerCoversPointException ex) {
        log.warn("No partner covers point lng={} lat={}", ex.longitude(), ex.latitude());
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
        problem.setTitle("No partner covers point");
        problem.setProperty("longitude", ex.longitude());
        problem.setProperty("latitude", ex.latitude());
        return problem;
    }

    @ExceptionHandler(InvalidGeometryException.class)
    public ProblemDetail handleInvalidGeometry(InvalidGeometryException ex) {
        log.warn("Invalid geometry: {}", ex.getMessage());
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, ex.getMessage());
        problem.setTitle("Invalid geometry");
        return problem;
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ProblemDetail handleMethodArgumentTypeMismatch(MethodArgumentTypeMismatchException ex) {
        log.warn("Invalid request parameter '{}': {}", ex.getName(), ex.getMessage());
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, ex.getMessage());
        problem.setTitle("Invalid request parameter");
        problem.setProperty("parameter", ex.getName());
        return problem;
    }

    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ProblemDetail handleMissingServletRequestParameter(MissingServletRequestParameterException ex) {
        log.warn("Missing request parameter '{}'", ex.getParameterName());
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, ex.getMessage());
        problem.setTitle("Missing request parameter");
        problem.setProperty("parameter", ex.getParameterName());
        return problem;
    }

}
