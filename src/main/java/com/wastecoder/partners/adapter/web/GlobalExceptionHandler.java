package com.wastecoder.partners.adapter.web;

import com.wastecoder.partners.domain.exception.DocumentAlreadyRegisteredException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(DocumentAlreadyRegisteredException.class)
    public ProblemDetail handleDocumentAlreadyRegistered(DocumentAlreadyRegisteredException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, ex.getMessage());
        problem.setTitle("Document already registered");
        problem.setProperty("document", ex.document());
        return problem;
    }
}
