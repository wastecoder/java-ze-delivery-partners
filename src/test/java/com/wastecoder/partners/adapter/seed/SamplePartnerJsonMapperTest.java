package com.wastecoder.partners.adapter.seed;

import com.wastecoder.partners.adapter.seed.dto.SampleMultiPolygonJson;
import com.wastecoder.partners.adapter.seed.dto.SamplePartnerJson;
import com.wastecoder.partners.adapter.seed.dto.SamplePointJson;
import com.wastecoder.partners.domain.Partner;
import com.wastecoder.partners.domain.exception.InvalidGeometryException;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class SamplePartnerJsonMapperTest {

    @Test
    @DisplayName("GIVEN a canonical sample JSON entry WHEN mapped THEN preserves id, document and the GeoJSON structure")
    void shouldMapCanonicalEntry() {
        // Given
        SamplePartnerJson json = new SamplePartnerJson(
                "1",
                "Adega Osasco",
                "Ze da Ambev",
                "02.453.716/000170",
                new SampleMultiPolygonJson(
                        "MultiPolygon",
                        List.of(List.of(List.of(
                                List.of(-43.36556, -22.99669),
                                List.of(-43.36539, -23.01928),
                                List.of(-43.26583, -23.01802),
                                List.of(-43.36556, -22.99669)
                        )))
                ),
                new SamplePointJson("Point", List.of(-46.57421, -21.785741))
        );

        // When
        Partner partner = Assertions.assertDoesNotThrow(() -> SamplePartnerJsonMapper.toPartner(json));

        // Then
        assertThat(partner.id().value()).isEqualTo("1");
        assertThat(partner.tradingName()).isEqualTo("Adega Osasco");
        assertThat(partner.ownerName()).isEqualTo("Ze da Ambev");
        assertThat(partner.document().value()).isEqualTo("02.453.716/000170");
        assertThat(partner.address().longitude()).isEqualTo(-46.57421);
        assertThat(partner.address().latitude()).isEqualTo(-21.785741);
        assertThat(partner.coverageArea().polygons()).hasSize(1);
        assertThat(partner.coverageArea().polygons().get(0).rings()).hasSize(1);
        assertThat(partner.coverageArea().polygons().get(0).rings().get(0).points()).hasSize(4);
    }

    @Test
    @DisplayName("GIVEN coordinate pair with wrong arity WHEN mapped THEN raises InvalidGeometryException")
    void shouldRejectCoordinatePairWithWrongArity() {
        // Given
        SamplePartnerJson json = new SamplePartnerJson(
                "9",
                "Trading",
                "Owner",
                "00000000000000/0001",
                new SampleMultiPolygonJson(
                        "MultiPolygon",
                        List.of(List.of(List.of(
                                List.of(0.0),
                                List.of(0.0, 0.0)
                        )))
                ),
                new SamplePointJson("Point", List.of(0.0, 0.0))
        );

        // When / Then
        Assertions.assertThrows(
                InvalidGeometryException.class,
                () -> SamplePartnerJsonMapper.toPartner(json)
        );
    }

    @Test
    @DisplayName("GIVEN null address WHEN mapped THEN raises InvalidGeometryException")
    void shouldRejectNullAddress() {
        // Given
        SamplePartnerJson json = new SamplePartnerJson(
                "9",
                "Trading",
                "Owner",
                "00000000000000/0001",
                new SampleMultiPolygonJson(
                        "MultiPolygon",
                        List.of(List.of(List.of(
                                List.of(0.0, 0.0),
                                List.of(1.0, 0.0),
                                List.of(1.0, 1.0),
                                List.of(0.0, 0.0)
                        )))
                ),
                null
        );

        // When / Then
        Assertions.assertThrows(
                InvalidGeometryException.class,
                () -> SamplePartnerJsonMapper.toPartner(json)
        );
    }
}
