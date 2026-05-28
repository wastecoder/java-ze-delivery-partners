package com.wastecoder.partners.adapter.web;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.wastecoder.partners.TestcontainersConfiguration;
import com.wastecoder.partners.adapter.persistence.PartnerDocument;
import com.wastecoder.partners.adapter.persistence.PartnerDocumentDatabase;
import com.wastecoder.partners.application.port.out.PartnerRepository;
import com.wastecoder.partners.testsupport.mother.CreatePartnerRequestPayloadMother;
import com.wastecoder.partners.testsupport.mother.DocumentMother;
import com.wastecoder.partners.testsupport.mother.MultiPolygonMother;
import com.wastecoder.partners.testsupport.mother.PartnerDocumentMother;
import com.wastecoder.partners.testsupport.mother.PartnerIdMother;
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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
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

    @Autowired
    private PartnerRepository repository;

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
                .andExpect(jsonPath("$.type").value("https://wastecoder.com/problems/document-already-registered"))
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

    @Test
    @DisplayName("GIVEN a partner persisted in MongoDB WHEN GET /partners/{id} THEN returns 200 with full PartnerResponse body")
    void shouldReturn200WithPersistedPartnerOnGetById() throws Exception {
        // Given
        PartnerDocument stored = database.save(PartnerDocumentMother.aValidPartnerDocument());

        // When / Then
        mockMvc.perform(get("/partners/{id}", stored.getId()))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(stored.getId()))
                .andExpect(jsonPath("$.tradingName").value(PartnerMother.DEFAULT_TRADING_NAME))
                .andExpect(jsonPath("$.ownerName").value(PartnerMother.DEFAULT_OWNER_NAME))
                .andExpect(jsonPath("$.document").value(DocumentMother.DEFAULT_VALUE))
                .andExpect(jsonPath("$.address.type").value("Point"))
                .andExpect(jsonPath("$.address.coordinates[0]").value(PointMother.DEFAULT_LONGITUDE))
                .andExpect(jsonPath("$.address.coordinates[1]").value(PointMother.DEFAULT_LATITUDE))
                .andExpect(jsonPath("$.coverageArea.type").value("MultiPolygon"));
    }

    @Test
    @DisplayName("GIVEN no partner persisted with the given id WHEN GET /partners/{id} THEN returns 404 with Problem Details carrying partnerId")
    void shouldReturn404WithProblemDetailWhenPartnerIsNotFound() throws Exception {
        // Given (collection emptied by @BeforeEach)

        // When / Then
        mockMvc.perform(get("/partners/{id}", PartnerIdMother.DEFAULT_VALUE))
                .andExpect(status().isNotFound())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.title").value("Partner not found"))
                .andExpect(jsonPath("$.type").value("https://wastecoder.com/problems/partner-not-found"))
                .andExpect(jsonPath("$.detail")
                        .value(org.hamcrest.Matchers.containsString(PartnerIdMother.DEFAULT_VALUE)))
                .andExpect(jsonPath("$.partnerId").value(PartnerIdMother.DEFAULT_VALUE));
    }

    @Test
    @DisplayName("GIVEN one partner covers the point WHEN GET /partners/search THEN returns 200 with that partner")
    void shouldReturn200WithCoveringPartnerOnSearch() throws Exception {
        // Given
        repository.save(PartnerMother.aPartnerCoveringSquareAroundOrigin());

        // When / Then
        mockMvc.perform(get("/partners/search")
                        .param("lng", String.valueOf(MultiPolygonMother.ORIGIN))
                        .param("lat", String.valueOf(MultiPolygonMother.ORIGIN)))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(PartnerMother.COVERING_ORIGIN_ID))
                .andExpect(jsonPath("$.document").value(PartnerMother.COVERING_ORIGIN_DOCUMENT));
    }

    @Test
    @DisplayName("GIVEN two partners cover the point WHEN GET /partners/search THEN returns the one with the nearest address")
    void shouldReturnNearestPartnerWhenMultipleCoverThePoint() throws Exception {
        // Given
        repository.save(PartnerMother.aPartnerCoveringOriginWithFarAddress());
        repository.save(PartnerMother.aPartnerCoveringOriginWithNearbyAddress());

        // When / Then
        mockMvc.perform(get("/partners/search")
                        .param("lng", String.valueOf(MultiPolygonMother.ORIGIN))
                        .param("lat", String.valueOf(MultiPolygonMother.ORIGIN)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(PartnerMother.COVERING_ORIGIN_ID));
    }

    @Test
    @DisplayName("GIVEN no partner covers the point WHEN GET /partners/search THEN returns 404 Problem Details with longitude and latitude")
    void shouldReturn404OnSearchWhenNoPartnerCoversThePoint() throws Exception {
        // Given (collection emptied by @BeforeEach)

        // When / Then
        mockMvc.perform(get("/partners/search")
                        .param("lng", "50")
                        .param("lat", "50"))
                .andExpect(status().isNotFound())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.title").value("No partner covers point"))
                .andExpect(jsonPath("$.type").value("https://wastecoder.com/problems/no-partner-covers-point"))
                .andExpect(jsonPath("$.longitude").value(50.0))
                .andExpect(jsonPath("$.latitude").value(50.0));
    }

    @Test
    @DisplayName("GIVEN coordinates out of range WHEN GET /partners/search THEN returns 400 Problem Details")
    void shouldReturn400OnSearchWhenCoordinatesAreOutOfRange() throws Exception {
        // Given / When / Then
        mockMvc.perform(get("/partners/search")
                        .param("lng", "200")
                        .param("lat", "0"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.title").value("Invalid geometry"))
                .andExpect(jsonPath("$.type").value("https://wastecoder.com/problems/invalid-geometry"));
    }

    private MockHttpServletRequestBuilder jsonPost(JsonNode body) throws Exception {
        return post("/partners")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsBytes(body));
    }
}
