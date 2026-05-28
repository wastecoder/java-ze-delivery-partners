package com.wastecoder.partners.adapter.web.logging;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.slf4j.MDC;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import java.io.IOException;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CorrelationIdFilterTest {

    private final CorrelationIdFilter filter = new CorrelationIdFilter();

    @AfterEach
    void clearMdc() {
        MDC.clear();
    }

    @Test
    @DisplayName("GIVEN request without X-Correlation-Id WHEN filter runs THEN it generates a UUID, exposes it in MDC and response header")
    void generatesIdWhenHeaderMissing() {
        // Given
        MockHttpServletRequest request = new MockHttpServletRequest();
        MockHttpServletResponse response = new MockHttpServletResponse();
        AtomicReference<String> mdcDuringChain = new AtomicReference<>();
        FilterChain chain = (req, res) -> mdcDuringChain.set(MDC.get(CorrelationIdFilter.MDC_KEY));

        // When
        assertDoesNotThrow(() -> filter.doFilter(request, response, chain));

        // Then
        String responseId = response.getHeader(CorrelationIdFilter.HEADER_NAME);
        assertThat(responseId).isNotBlank();
        assertThat(UUID.fromString(responseId)).isNotNull();
        assertThat(mdcDuringChain.get()).isEqualTo(responseId);
        assertThat(MDC.get(CorrelationIdFilter.MDC_KEY)).isNull();
    }

    @Test
    @DisplayName("GIVEN request with a valid X-Correlation-Id WHEN filter runs THEN the same id is reused")
    void reusesIncomingValidId() {
        // Given
        String incoming = "trace-abc-123";
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader(CorrelationIdFilter.HEADER_NAME, incoming);
        MockHttpServletResponse response = new MockHttpServletResponse();
        AtomicReference<String> mdcDuringChain = new AtomicReference<>();
        FilterChain chain = (req, res) -> mdcDuringChain.set(MDC.get(CorrelationIdFilter.MDC_KEY));

        // When
        assertDoesNotThrow(() -> filter.doFilter(request, response, chain));

        // Then
        assertThat(response.getHeader(CorrelationIdFilter.HEADER_NAME)).isEqualTo(incoming);
        assertThat(mdcDuringChain.get()).isEqualTo(incoming);
    }

    @Test
    @DisplayName("GIVEN request with malformed X-Correlation-Id WHEN filter runs THEN a fresh UUID replaces it")
    void rejectsMalformedIncomingId() {
        // Given
        String malformed = "bad id with spaces!";
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader(CorrelationIdFilter.HEADER_NAME, malformed);
        MockHttpServletResponse response = new MockHttpServletResponse();
        FilterChain chain = (req, res) -> { };

        // When
        assertDoesNotThrow(() -> filter.doFilter(request, response, chain));

        // Then
        String responseId = response.getHeader(CorrelationIdFilter.HEADER_NAME);
        assertThat(responseId).isNotEqualTo(malformed);
        assertThat(UUID.fromString(responseId)).isNotNull();
    }

    @Test
    @DisplayName("GIVEN downstream chain throws WHEN filter runs THEN MDC is cleaned up")
    void cleansUpMdcOnChainFailure() {
        // Given
        MockHttpServletRequest request = new MockHttpServletRequest();
        MockHttpServletResponse response = new MockHttpServletResponse();
        FilterChain failingChain = (req, res) -> { throw new ServletException("boom"); };

        // When
        ServletException ex = assertThrows(ServletException.class,
                () -> filter.doFilter(request, response, failingChain));

        // Then
        assertThat(ex.getMessage()).isEqualTo("boom");
        assertThat(MDC.get(CorrelationIdFilter.MDC_KEY)).isNull();
    }

    @Test
    @DisplayName("GIVEN request with blank X-Correlation-Id WHEN filter runs THEN a fresh UUID is generated")
    void generatesIdWhenIncomingIsBlank() throws ServletException, IOException {
        // Given
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader(CorrelationIdFilter.HEADER_NAME, "   ");
        MockHttpServletResponse response = new MockHttpServletResponse();
        FilterChain chain = (req, res) -> { };

        // When
        filter.doFilter(request, response, chain);

        // Then
        String responseId = response.getHeader(CorrelationIdFilter.HEADER_NAME);
        assertThat(responseId).isNotBlank();
        assertThat(UUID.fromString(responseId)).isNotNull();
    }
}
