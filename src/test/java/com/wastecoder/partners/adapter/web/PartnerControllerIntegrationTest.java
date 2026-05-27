package com.wastecoder.partners.adapter.web;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.wastecoder.partners.TestcontainersConfiguration;
import com.wastecoder.partners.adapter.persistence.PartnerDocument;
import com.wastecoder.partners.adapter.persistence.PartnerDocumentDatabase;
import com.wastecoder.partners.testsupport.mother.CreatePartnerRequestPayloadMother;
import com.wastecoder.partners.testsupport.mother.DocumentMother;
import com.wastecoder.partners.testsupport.mother.PartnerMother;
import com.wastecoder.partners.testsupport.mother.PointMother;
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
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class PartnerControllerIntegrationTest {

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
    @DisplayName("GIVEN valid payload WHEN POST /partners THEN persists the partner in MongoDB and returns 201 with Location and body")
    void shouldPersistPartnerAndReturn201OnHappyPath() throws Exception {
        // Given / When
        MvcResult result = mockMvc.perform(jsonPost(validPayload))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").isNotEmpty())
                .andExpect(jsonPath("$.tradingName").value(PartnerMother.DEFAULT_TRADING_NAME))
                .andExpect(jsonPath("$.ownerName").value(PartnerMother.DEFAULT_OWNER_NAME))
                .andExpect(jsonPath("$.document").value(DocumentMother.DEFAULT_VALUE))
                .andExpect(jsonPath("$.address.type").value("Point"))
                .andExpect(jsonPath("$.coverageArea.type").value("MultiPolygon"))
                .andReturn();

        // Then
        String createdId = objectMapper.readTree(result.getResponse().getContentAsByteArray())
                .get("id").asText();
        assertThat(createdId).isNotBlank();

        Optional<PartnerDocument> stored = database.findById(createdId);
        assertThat(stored).isPresent();
        PartnerDocument document = stored.get();
        assertThat(document.getTradingName()).isEqualTo(PartnerMother.DEFAULT_TRADING_NAME);
        assertThat(document.getOwnerName()).isEqualTo(PartnerMother.DEFAULT_OWNER_NAME);
        assertThat(document.getDocument()).isEqualTo(DocumentMother.DEFAULT_VALUE);
        assertThat(document.getAddress().getX()).isEqualTo(PointMother.DEFAULT_LONGITUDE);
        assertThat(document.getAddress().getY()).isEqualTo(PointMother.DEFAULT_LATITUDE);
        assertThat(document.getCoverageArea().getCoordinates()).hasSize(1);
    }

    @Test
    @DisplayName("GIVEN a partner already persisted WHEN POST /partners with the same document THEN returns 409 Problem Details and does not persist a second document")
    void shouldReturn409WhenDocumentIsAlreadyRegistered() throws Exception {
        // Given
        mockMvc.perform(jsonPost(validPayload))
                .andExpect(status().isCreated());

        // When / Then
        mockMvc.perform(jsonPost(validPayload))
                .andExpect(status().isConflict())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.title").value("Document already registered"))
                .andExpect(jsonPath("$.document").value(DocumentMother.DEFAULT_VALUE));

        assertThat(database.count()).isEqualTo(1);
    }

    @Test
    @DisplayName("GIVEN payload missing tradingName WHEN POST /partners THEN returns 400 and does not touch MongoDB")
    void shouldReturn400WhenPayloadIsInvalidAndNotPersist() throws Exception {
        // Given
        validPayload.remove("tradingName");

        // When / Then
        mockMvc.perform(jsonPost(validPayload))
                .andExpect(status().isBadRequest());

        assertThat(database.count()).isZero();
    }

    private MockHttpServletRequestBuilder jsonPost(JsonNode body) throws Exception {
        return post("/partners")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsBytes(body));
    }
}
