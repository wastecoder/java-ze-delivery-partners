package com.wastecoder.partners.domain.geo;

import com.wastecoder.partners.domain.exception.InvalidGeometryException;
import com.wastecoder.partners.testsupport.mother.PointMother;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class PointTest {

    @Test
    @DisplayName("GIVEN longitude and latitude within range WHEN constructing Point THEN does not throw and exposes the same coordinates")
    void shouldConstructPointWithValidCoordinates() {
        // Given
        double longitude = PointMother.DEFAULT_LONGITUDE;
        double latitude = PointMother.DEFAULT_LATITUDE;

        // When
        Point point = Assertions.assertDoesNotThrow(() -> new Point(longitude, latitude));

        // Then
        assertThat(point.longitude()).isEqualTo(longitude);
        assertThat(point.latitude()).isEqualTo(latitude);
    }

    @Test
    @DisplayName("GIVEN longitude below -180 WHEN constructing Point THEN throws InvalidGeometryException")
    void shouldRejectLongitudeBelowMinimum() {
        // When / Then
        InvalidGeometryException exception = Assertions.assertThrows(
                InvalidGeometryException.class,
                () -> new Point(-180.1, 0.0)
        );
        assertThat(exception.getMessage()).contains("longitude out of range");
    }

    @Test
    @DisplayName("GIVEN longitude above 180 WHEN constructing Point THEN throws InvalidGeometryException")
    void shouldRejectLongitudeAboveMaximum() {
        // When / Then
        InvalidGeometryException exception = Assertions.assertThrows(
                InvalidGeometryException.class,
                () -> new Point(180.1, 0.0)
        );
        assertThat(exception.getMessage()).contains("longitude out of range");
    }

    @Test
    @DisplayName("GIVEN latitude below -90 WHEN constructing Point THEN throws InvalidGeometryException")
    void shouldRejectLatitudeBelowMinimum() {
        // When / Then
        InvalidGeometryException exception = Assertions.assertThrows(
                InvalidGeometryException.class,
                () -> new Point(0.0, -90.1)
        );
        assertThat(exception.getMessage()).contains("latitude out of range");
    }

    @Test
    @DisplayName("GIVEN latitude above 90 WHEN constructing Point THEN throws InvalidGeometryException")
    void shouldRejectLatitudeAboveMaximum() {
        // When / Then
        InvalidGeometryException exception = Assertions.assertThrows(
                InvalidGeometryException.class,
                () -> new Point(0.0, 90.1)
        );
        assertThat(exception.getMessage()).contains("latitude out of range");
    }
}
