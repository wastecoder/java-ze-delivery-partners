package com.wastecoder.partners.adapter.web;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.wastecoder.partners.application.port.in.CreatePartnerUseCase;
import com.wastecoder.partners.application.viewmodel.CreatePartnerCommand;
import com.wastecoder.partners.domain.Document;
import com.wastecoder.partners.domain.Partner;
import com.wastecoder.partners.domain.PartnerId;
import com.wastecoder.partners.domain.geo.LinearRing;
import com.wastecoder.partners.domain.geo.MultiPolygon;
import com.wastecoder.partners.domain.geo.Point;
import com.wastecoder.partners.domain.geo.Polygon;
import org.junit.jupiter.api.BeforeEach;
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
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(PartnerController.class)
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

    private ObjectNode validPayload;

    @BeforeEach
    void setUp() {
        validPayload = buildValidPayload();
    }

    @Test
    void shouldReturn201AndLocationOnHappyPath() throws Exception {
        Partner created = new Partner(
                new PartnerId("abc-123"),
                "Adega da Cerveja - Pinheiros",
                "Zé da Silva",
                new Document("1432132123891/0001"),
                sampleMultiPolygon(),
                new Point(-46.57421, -21.785741)
        );
        when(createPartnerUseCase.execute(any())).thenReturn(created);

        mockMvc.perform(jsonPost(validPayload))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", org.hamcrest.Matchers.endsWith("/partners/abc-123")))
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value("abc-123"))
                .andExpect(jsonPath("$.tradingName").value("Adega da Cerveja - Pinheiros"))
                .andExpect(jsonPath("$.ownerName").value("Zé da Silva"))
                .andExpect(jsonPath("$.document").value("1432132123891/0001"))
                .andExpect(jsonPath("$.address.type").value("Point"))
                .andExpect(jsonPath("$.address.coordinates[0]").value(-46.57421))
                .andExpect(jsonPath("$.address.coordinates[1]").value(-21.785741))
                .andExpect(jsonPath("$.coverageArea.type").value("MultiPolygon"))
                .andExpect(jsonPath("$.coverageArea.coordinates[0][0][0][0]").value(30.0))
                .andExpect(jsonPath("$.coverageArea.coordinates[0][0][0][1]").value(20.0));

        ArgumentCaptor<CreatePartnerCommand> captor = ArgumentCaptor.forClass(CreatePartnerCommand.class);
        verify(createPartnerUseCase).execute(captor.capture());
        CreatePartnerCommand command = captor.getValue();
        assertThat(command.tradingName()).isEqualTo("Adega da Cerveja - Pinheiros");
        assertThat(command.ownerName()).isEqualTo("Zé da Silva");
        assertThat(command.document()).isEqualTo(new Document("1432132123891/0001"));
        assertThat(command.address()).isEqualTo(new Point(-46.57421, -21.785741));
        assertThat(command.coverageArea().polygons()).hasSize(1);
    }

    @Test
    void shouldReturn400WhenTradingNameIsMissing() throws Exception {
        validPayload.remove("tradingName");

        mockMvc.perform(jsonPost(validPayload))
                .andExpect(status().isBadRequest());

        verify(createPartnerUseCase, never()).execute(any());
    }

    @Test
    void shouldReturn400WhenAddressTypeIsInvalid() throws Exception {
        ((ObjectNode) validPayload.get("address")).put("type", "LineString");

        mockMvc.perform(jsonPost(validPayload))
                .andExpect(status().isBadRequest());

        verify(createPartnerUseCase, never()).execute(any());
    }

    @Test
    void shouldReturn400WhenAddressIsMissing() throws Exception {
        validPayload.remove("address");

        mockMvc.perform(jsonPost(validPayload))
                .andExpect(status().isBadRequest());

        verify(createPartnerUseCase, never()).execute(any());
    }

    @Test
    void shouldReturn400WhenCoverageAreaTypeIsInvalid() throws Exception {
        ((ObjectNode) validPayload.get("coverageArea")).put("type", "Polygon");

        mockMvc.perform(jsonPost(validPayload))
                .andExpect(status().isBadRequest());

        verify(createPartnerUseCase, never()).execute(any());
    }

    @Test
    void shouldReturn400WhenAddressCoordinatesHaveWrongSize() throws Exception {
        ArrayNode coords = objectMapper.createArrayNode().add(10.0);
        ((ObjectNode) validPayload.get("address")).set("coordinates", coords);

        mockMvc.perform(jsonPost(validPayload))
                .andExpect(status().isBadRequest());

        verify(createPartnerUseCase, never()).execute(any());
    }

    private MockHttpServletRequestBuilder jsonPost(JsonNode body) throws Exception {
        return post("/partners")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsBytes(body));
    }

    private ObjectNode buildValidPayload() {
        ObjectNode payload = objectMapper.createObjectNode();
        payload.put("tradingName", "Adega da Cerveja - Pinheiros");
        payload.put("ownerName", "Zé da Silva");
        payload.put("document", "1432132123891/0001");

        ObjectNode coverageArea = objectMapper.createObjectNode();
        coverageArea.put("type", "MultiPolygon");
        coverageArea.set("coordinates", buildSampleMultiPolygonCoordinates());
        payload.set("coverageArea", coverageArea);

        ObjectNode address = objectMapper.createObjectNode();
        address.put("type", "Point");
        ArrayNode addressCoords = objectMapper.createArrayNode();
        addressCoords.add(-46.57421);
        addressCoords.add(-21.785741);
        address.set("coordinates", addressCoords);
        payload.set("address", address);

        return payload;
    }

    private ArrayNode buildSampleMultiPolygonCoordinates() {
        // Shape: [ [ [ [lng, lat], ... ] ] ] — one polygon, one closed ring of 4 points.
        ArrayNode multiPolygon = objectMapper.createArrayNode();
        ArrayNode polygon = objectMapper.createArrayNode();
        ArrayNode ring = objectMapper.createArrayNode();
        ring.add(point(30, 20));
        ring.add(point(45, 40));
        ring.add(point(10, 40));
        ring.add(point(30, 20));
        polygon.add(ring);
        multiPolygon.add(polygon);
        return multiPolygon;
    }

    private ArrayNode point(double lng, double lat) {
        ArrayNode p = objectMapper.createArrayNode();
        p.add(lng);
        p.add(lat);
        return p;
    }

    private static MultiPolygon sampleMultiPolygon() {
        List<Point> points = List.of(
                new Point(30, 20),
                new Point(45, 40),
                new Point(10, 40),
                new Point(30, 20)
        );
        return new MultiPolygon(List.of(new Polygon(List.of(new LinearRing(points)))));
    }
}
