package com.wastecoder.partners.adapter.web;

import com.wastecoder.partners.domain.exception.DomainException;
import com.wastecoder.partners.domain.exception.InvalidDomainValueException;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.constraints.NotBlank;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class GlobalExceptionHandlerTest {

    private static final String PROBLEM_BASE_URI = "https://test.example/problems";

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders
                .standaloneSetup(new ProbeController())
                .setControllerAdvice(new GlobalExceptionHandler(PROBLEM_BASE_URI))
                .build();
    }

    @Test
    @DisplayName("GIVEN endpoint throws InvalidDomainValueException WHEN called THEN returns 400 Problem Details with invalid-domain-value type")
    void shouldReturn400ForInvalidDomainValueException() throws Exception {
        // Given / When / Then
        mockMvc.perform(get("/probe/invalid-domain-value"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.title").value("Invalid domain value"))
                .andExpect(jsonPath("$.type").value(PROBLEM_BASE_URI + "/invalid-domain-value"))
                .andExpect(jsonPath("$.detail").value("invalid value sample"));
    }

    @Test
    @DisplayName("GIVEN endpoint throws an unmapped DomainException subclass WHEN called THEN the catch-all returns 400 Problem Details with domain-error type")
    void shouldReturn400ForUnmappedDomainException() throws Exception {
        // Given / When / Then
        mockMvc.perform(get("/probe/unmapped-domain"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.title").value("Domain error"))
                .andExpect(jsonPath("$.type").value(PROBLEM_BASE_URI + "/domain-error"))
                .andExpect(jsonPath("$.detail").value("unmapped domain failure"));
    }

    @Test
    @DisplayName("GIVEN endpoint throws ConstraintViolationException with two violations WHEN called THEN returns 400 Problem Details with validation-failed type and errors array")
    void shouldReturn400ForConstraintViolationException() throws Exception {
        // Given / When / Then
        mockMvc.perform(get("/probe/constraint-violation"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.title").value("Validation failed"))
                .andExpect(jsonPath("$.type").value(PROBLEM_BASE_URI + "/validation-failed"))
                .andExpect(jsonPath("$.detail").value("Validation failed: 2 error(s)"))
                .andExpect(jsonPath("$.errors.length()").value(2))
                .andExpect(jsonPath("$.errors[*].field",
                        org.hamcrest.Matchers.containsInAnyOrder("first", "second")));
    }

    @Test
    @DisplayName("GIVEN endpoint throws an unexpected RuntimeException carrying internal info WHEN called THEN returns 500 Problem Details with a generic detail that does not leak the exception message")
    void shouldReturn500WithGenericDetailAndNotLeakInternalMessage() throws Exception {
        // Given / When
        MvcResult result = mockMvc.perform(get("/probe/unexpected"))
                .andExpect(status().isInternalServerError())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(500))
                .andExpect(jsonPath("$.title").value("Internal server error"))
                .andExpect(jsonPath("$.type").value(PROBLEM_BASE_URI + "/internal-server-error"))
                .andExpect(jsonPath("$.detail").value("An unexpected error occurred"))
                .andReturn();

        // Then
        String body = result.getResponse().getContentAsString();
        assertThat(body).doesNotContain("internal stack trace secret");
    }

    @RestController
    static class ProbeController {

        private final Validator validator = Validation.buildDefaultValidatorFactory().getValidator();

        @GetMapping("/probe/invalid-domain-value")
        public void invalidDomainValue() {
            throw new InvalidDomainValueException("invalid value sample");
        }

        @GetMapping("/probe/unmapped-domain")
        public void unmappedDomain() {
            throw new UnmappedDomainException("unmapped domain failure");
        }

        @GetMapping("/probe/constraint-violation")
        public void constraintViolation() {
            Set<ConstraintViolation<TwoFieldPayload>> violations =
                    validator.validate(new TwoFieldPayload(null, null));
            throw new ConstraintViolationException(violations);
        }

        @GetMapping("/probe/unexpected")
        public void unexpected() {
            throw new RuntimeException("internal stack trace secret");
        }
    }

    static final class UnmappedDomainException extends DomainException {
        UnmappedDomainException(String message) {
            super(message);
        }
    }

    record TwoFieldPayload(
            @NotBlank(message = "first must not be blank") String first,
            @NotBlank(message = "second must not be blank") String second) {
    }
}
