package com.wastecoder.partners.domain.geo;

import com.wastecoder.partners.domain.exception.InvalidGeometryException;
import com.wastecoder.partners.testsupport.mother.MultiPolygonMother;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class MultiPolygonTest {

    @Test
    @DisplayName("GIVEN at least one polygon WHEN constructing MultiPolygon THEN does not throw and exposes the same polygons")
    void shouldConstructMultiPolygonWithValidPolygons() {
        // Given / When
        MultiPolygon multiPolygon = Assertions.assertDoesNotThrow(MultiPolygonMother::aValidMultiPolygon);

        // Then
        assertThat(multiPolygon.polygons()).hasSize(1);
    }

    @Test
    @DisplayName("GIVEN null polygons WHEN constructing MultiPolygon THEN throws NullPointerException")
    void shouldRejectNullPolygons() {
        // When / Then
        Assertions.assertThrows(
                NullPointerException.class,
                () -> new MultiPolygon(null)
        );
    }

    @Test
    @DisplayName("GIVEN empty polygons WHEN constructing MultiPolygon THEN throws InvalidGeometryException")
    void shouldRejectEmptyPolygons() {
        // Given
        List<Polygon> empty = List.of();

        // When / Then
        InvalidGeometryException exception = Assertions.assertThrows(
                InvalidGeometryException.class,
                () -> new MultiPolygon(empty)
        );
        assertThat(exception.getMessage()).contains("multipolygon must have at least one polygon");
    }
}
