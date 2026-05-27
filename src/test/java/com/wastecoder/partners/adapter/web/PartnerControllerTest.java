package com.wastecoder.partners.adapter.web;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.wastecoder.partners.application.port.in.CreatePartnerUseCase;
import com.wastecoder.partners.application.port.in.GetPartnerUseCase;
import com.wastecoder.partners.application.viewmodel.CreatePartnerCommand;
import com.wastecoder.partners.domain.PartnerId;
import com.wastecoder.partners.domain.exception.DocumentAlreadyRegisteredException;
import com.wastecoder.partners.domain.exception.PartnerNotFoundException;
import com.wastecoder.partners.testsupport.mother.CreatePartnerRequestPayloadMother;
import com.wastecoder.partners.testsupport.mother.DocumentMother;
import com.wastecoder.partners.testsupport.mother.PartnerIdMother;
import com.wastecoder.partners.testsupport.mother.PartnerMother;
import com.wastecoder.partners.testsupport.mother.PointMother;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.ImportAutoConfiguration;
import org.springframework.boot.autoconfigure.mongo.MongoAutoConfiguration;
import org.springframework.boot.autoconfigure.mongo.MongoReactiveAutoConfiguration;
import org.springframework.boot.autoconfigure.data.mongo.MongoDataAutoConfiguration;
import org.springframework.boot.autoconfigure.data.mongo.MongoReactiveDataAutoConfiguration;
import org.springframework.boot.autoconfigure.data.mongo.MongoRepositoriesAutoConfiguration;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(PartnerController.class)
@Import(GlobalExceptionHandler.class)
@ImportAutoConfiguration(exclude = {
        MongoAutoConfiguration.class,
        MongoDataAutoConfiguration.class,
        MongoRepositoriesAutoConfiguration.class,
        MongoReactiveAutoConfiguration.class,
        MongoReactiveDataAutoConfiguration.class
})
class PartnerControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private CreatePartnerUseCase createPartnerUseCase;

    @MockitoBean
    private GetPartnerUseCase getPartnerUseCase;

    private ObjectNode validPayload;

    @BeforeEach
    void setUp() {
        validPayload = CreatePartnerRequestPayloadMother.aValidPayload(objectMapper);
    }

    @Test
    @DisplayName("GIVEN valid create-partner payload WHEN POST /partners THEN returns 201 with Location, JSON body and forwards the command to the use case")
    void shouldReturn201AndLocationOnHappyPath() throws Exception {
        // Given
        when(createPartnerUseCase.execute(any())).thenReturn(PartnerMother.aValidPartner());

        // When / Then
        mockMvc.perform(jsonPost(validPayload))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location",
                        org.hamcrest.Matchers.endsWith("/partners/" + PartnerIdMother.DEFAULT_VALUE)))
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(PartnerIdMother.DEFAULT_VALUE))
                .andExpect(jsonPath("$.tradingName").value(PartnerMother.DEFAULT_TRADING_NAME))
                .andExpect(jsonPath("$.ownerName").value(PartnerMother.DEFAULT_OWNER_NAME))
                .andExpect(jsonPath("$.document").value(DocumentMother.DEFAULT_VALUE))
                .andExpect(jsonPath("$.address.type").value("Point"))
                .andExpect(jsonPath("$.address.coordinates[0]").value(PointMother.DEFAULT_LONGITUDE))
                .andExpect(jsonPath("$.address.coordinates[1]").value(PointMother.DEFAULT_LATITUDE))
                .andExpect(jsonPath("$.coverageArea.type").value("MultiPolygon"))
                .andExpect(jsonPath("$.coverageArea.coordinates[0][0][0][0]").value(30.0))
                .andExpect(jsonPath("$.coverageArea.coordinates[0][0][0][1]").value(20.0));

        ArgumentCaptor<CreatePartnerCommand> captor = ArgumentCaptor.forClass(CreatePartnerCommand.class);
        verify(createPartnerUseCase).execute(captor.capture());
        CreatePartnerCommand command = captor.getValue();
        assertThat(command.tradingName()).isEqualTo(PartnerMother.DEFAULT_TRADING_NAME);
        assertThat(command.ownerName()).isEqualTo(PartnerMother.DEFAULT_OWNER_NAME);
        assertThat(command.document()).isEqualTo(DocumentMother.aValidDocument());
        assertThat(command.address()).isEqualTo(PointMother.aValidPoint());
        assertThat(command.coverageArea().polygons()).hasSize(1);
    }

    @Test
    @DisplayName("GIVEN payload missing tradingName WHEN POST /partners THEN returns 400 and does not invoke the use case")
    void shouldReturn400WhenTradingNameIsMissing() throws Exception {
        // Given
        validPayload.remove("tradingName");

        // When / Then
        mockMvc.perform(jsonPost(validPayload))
                .andExpect(status().isBadRequest());

        verify(createPartnerUseCase, never()).execute(any());
    }

    @Test
    @DisplayName("GIVEN payload with address.type not equal to Point WHEN POST /partners THEN returns 400 and does not invoke the use case")
    void shouldReturn400WhenAddressTypeIsInvalid() throws Exception {
        // Given
        ((ObjectNode) validPayload.get("address")).put("type", "LineString");

        // When / Then
        mockMvc.perform(jsonPost(validPayload))
                .andExpect(status().isBadRequest());

        verify(createPartnerUseCase, never()).execute(any());
    }

    @Test
    @DisplayName("GIVEN payload missing address WHEN POST /partners THEN returns 400 and does not invoke the use case")
    void shouldReturn400WhenAddressIsMissing() throws Exception {
        // Given
        validPayload.remove("address");

        // When / Then
        mockMvc.perform(jsonPost(validPayload))
                .andExpect(status().isBadRequest());

        verify(createPartnerUseCase, never()).execute(any());
    }

    @Test
    @DisplayName("GIVEN payload with coverageArea.type not equal to MultiPolygon WHEN POST /partners THEN returns 400 and does not invoke the use case")
    void shouldReturn400WhenCoverageAreaTypeIsInvalid() throws Exception {
        // Given
        ((ObjectNode) validPayload.get("coverageArea")).put("type", "Polygon");

        // When / Then
        mockMvc.perform(jsonPost(validPayload))
                .andExpect(status().isBadRequest());

        verify(createPartnerUseCase, never()).execute(any());
    }

    @Test
    @DisplayName("GIVEN payload with address.coordinates of wrong size WHEN POST /partners THEN returns 400 and does not invoke the use case")
    void shouldReturn400WhenAddressCoordinatesHaveWrongSize() throws Exception {
        // Given
        ArrayNode coords = objectMapper.createArrayNode().add(10.0);
        ((ObjectNode) validPayload.get("address")).set("coordinates", coords);

        // When / Then
        mockMvc.perform(jsonPost(validPayload))
                .andExpect(status().isBadRequest());

        verify(createPartnerUseCase, never()).execute(any());
    }

    @Test
    @DisplayName("GIVEN use case throws DocumentAlreadyRegisteredException WHEN POST /partners THEN returns 409 with ProblemDetail body")
    void shouldReturn409WithProblemDetailWhenDocumentAlreadyRegistered() throws Exception {
        // Given
        when(createPartnerUseCase.execute(any()))
                .thenThrow(new DocumentAlreadyRegisteredException(DocumentMother.DEFAULT_VALUE, null));

        // When / Then
        mockMvc.perform(jsonPost(validPayload))
                .andExpect(status().isConflict())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.title").value("Document already registered"))
                .andExpect(jsonPath("$.detail")
                        .value(org.hamcrest.Matchers.containsString(DocumentMother.DEFAULT_VALUE)))
                .andExpect(jsonPath("$.document").value(DocumentMother.DEFAULT_VALUE));
    }

    @Test
    @DisplayName("GIVEN existing id WHEN GET /partners/{id} THEN returns 200 with PartnerResponse body and forwards id to the use case")
    void shouldReturn200WithPartnerWhenIdExists() throws Exception {
        // Given
        when(getPartnerUseCase.execute(any(PartnerId.class))).thenReturn(PartnerMother.aValidPartner());

        // When / Then
        mockMvc.perform(get("/partners/{id}", PartnerIdMother.DEFAULT_VALUE))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(PartnerIdMother.DEFAULT_VALUE))
                .andExpect(jsonPath("$.tradingName").value(PartnerMother.DEFAULT_TRADING_NAME))
                .andExpect(jsonPath("$.ownerName").value(PartnerMother.DEFAULT_OWNER_NAME))
                .andExpect(jsonPath("$.document").value(DocumentMother.DEFAULT_VALUE))
                .andExpect(jsonPath("$.address.type").value("Point"))
                .andExpect(jsonPath("$.address.coordinates[0]").value(PointMother.DEFAULT_LONGITUDE))
                .andExpect(jsonPath("$.address.coordinates[1]").value(PointMother.DEFAULT_LATITUDE))
                .andExpect(jsonPath("$.coverageArea.type").value("MultiPolygon"));

        ArgumentCaptor<PartnerId> captor = ArgumentCaptor.forClass(PartnerId.class);
        verify(getPartnerUseCase).execute(captor.capture());
        assertThat(captor.getValue().value()).isEqualTo(PartnerIdMother.DEFAULT_VALUE);
    }

    @Test
    @DisplayName("GIVEN use case throws PartnerNotFoundException WHEN GET /partners/{id} THEN returns 404 with ProblemDetail body carrying partnerId")
    void shouldReturn404WithProblemDetailWhenPartnerIsNotFound() throws Exception {
        // Given
        when(getPartnerUseCase.execute(any(PartnerId.class)))
                .thenThrow(new PartnerNotFoundException(PartnerIdMother.DEFAULT_VALUE));

        // When / Then
        mockMvc.perform(get("/partners/{id}", PartnerIdMother.DEFAULT_VALUE))
                .andExpect(status().isNotFound())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.title").value("Partner not found"))
                .andExpect(jsonPath("$.detail")
                        .value(org.hamcrest.Matchers.containsString(PartnerIdMother.DEFAULT_VALUE)))
                .andExpect(jsonPath("$.partnerId").value(PartnerIdMother.DEFAULT_VALUE));
    }

    private MockHttpServletRequestBuilder jsonPost(JsonNode body) throws Exception {
        return post("/partners")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsBytes(body));
    }
}
