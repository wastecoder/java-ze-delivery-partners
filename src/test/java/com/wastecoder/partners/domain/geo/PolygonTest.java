package com.wastecoder.partners.domain.geo;

import com.wastecoder.partners.domain.exception.InvalidGeometryException;
import com.wastecoder.partners.testsupport.mother.PolygonMother;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class PolygonTest {

    @Test
    @DisplayName("GIVEN at least one ring WHEN constructing Polygon THEN does not throw and exposes the same rings")
    void shouldConstructPolygonWithValidRings() {
        // Given / When
        Polygon polygon = Assertions.assertDoesNotThrow(PolygonMother::aValidPolygon);

        // Then
        assertThat(polygon.rings()).hasSize(1);
    }

    @Test
    @DisplayName("GIVEN null rings WHEN constructing Polygon THEN throws NullPointerException")
    void shouldRejectNullRings() {
        // When / Then
        Assertions.assertThrows(
                NullPointerException.class,
                () -> new Polygon(null)
        );
    }

    @Test
    @DisplayName("GIVEN empty rings WHEN constructing Polygon THEN throws InvalidGeometryException")
    void shouldRejectEmptyRings() {
        // Given
        List<LinearRing> empty = List.of();

        // When / Then
        InvalidGeometryException exception = Assertions.assertThrows(
                InvalidGeometryException.class,
                () -> new Polygon(empty)
        );
        assertThat(exception.getMessage()).contains("polygon must have at least one ring");
    }
}
