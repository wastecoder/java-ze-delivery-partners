package com.wastecoder.partners.adapter.web;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.wastecoder.partners.TestcontainersConfiguration;
import com.wastecoder.partners.adapter.persistence.PartnerDocumentDatabase;
import com.wastecoder.partners.adapter.web.logging.CorrelationIdFilter;
import com.wastecoder.partners.testsupport.mother.CreatePartnerRequestPayloadMother;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class CorrelationIdIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private PartnerDocumentDatabase database;

    private ObjectNode validPayload;

    @BeforeEach
    void setUp() {
        database.deleteAll();
        validPayload = CreatePartnerRequestPayloadMother.aValidPayload(objectMapper);
    }

    @Test
    @DisplayName("GIVEN request without X-Correlation-Id WHEN POST /partners THEN response carries a generated UUID header")
    void generatesCorrelationIdWhenHeaderMissing() throws Exception {
        // Given / When
        MvcResult result = mockMvc.perform(post("/partners")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsBytes(validPayload)))
                .andExpect(status().isCreated())
                .andExpect(header().exists(CorrelationIdFilter.HEADER_NAME))
                .andReturn();

        // Then
        String generated = result.getResponse().getHeader(CorrelationIdFilter.HEADER_NAME);
        assertThat(generated).isNotBlank();
        assertThat(UUID.fromString(generated)).isNotNull();
    }

    @Test
    @DisplayName("GIVEN request with X-Correlation-Id WHEN POST /partners THEN response echoes the same value")
    void echoesIncomingCorrelationId() throws Exception {
        // Given
        String incoming = "trace-abc-123";

        // When / Then
        mockMvc.perform(post("/partners")
                        .header(CorrelationIdFilter.HEADER_NAME, incoming)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsBytes(validPayload)))
                .andExpect(status().isCreated())
                .andExpect(header().string(CorrelationIdFilter.HEADER_NAME, incoming));
    }
}
