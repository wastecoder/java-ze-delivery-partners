package com.wastecoder.partners.domain.geo;

import com.wastecoder.partners.domain.exception.InvalidGeometryException;
import com.wastecoder.partners.testsupport.mother.LinearRingMother;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class LinearRingTest {

    @Test
    @DisplayName("GIVEN closed list with at least 4 points WHEN constructing LinearRing THEN does not throw and exposes the same points")
    void shouldConstructLinearRingWithValidPoints() {
        // Given / When
        LinearRing ring = Assertions.assertDoesNotThrow(LinearRingMother::aValidRing);

        // Then
        assertThat(ring.points()).hasSize(4);
        assertThat(ring.points().get(0)).isEqualTo(ring.points().get(ring.points().size() - 1));
    }

    @Test
    @DisplayName("GIVEN null points WHEN constructing LinearRing THEN throws NullPointerException")
    void shouldRejectNullPoints() {
        // When / Then
        Assertions.assertThrows(
                NullPointerException.class,
                () -> new LinearRing(null)
        );
    }

    @Test
    @DisplayName("GIVEN fewer than 4 points WHEN constructing LinearRing THEN throws InvalidGeometryException")
    void shouldRejectTooFewPoints() {
        // Given
        List<Point> tooFew = List.of(
                new Point(0, 0),
                new Point(1, 0),
                new Point(0, 0)
        );

        // When / Then
        InvalidGeometryException exception = Assertions.assertThrows(
                InvalidGeometryException.class,
                () -> new LinearRing(tooFew)
        );
        assertThat(exception.getMessage()).contains("linear ring must have at least 4 points");
    }

    @Test
    @DisplayName("GIVEN first point not equal to last WHEN constructing LinearRing THEN throws InvalidGeometryException")
    void shouldRejectNotClosedRing() {
        // Given
        List<Point> notClosed = List.of(
                new Point(0, 0),
                new Point(1, 0),
                new Point(1, 1),
                new Point(0, 1)
        );

        // When / Then
        InvalidGeometryException exception = Assertions.assertThrows(
                InvalidGeometryException.class,
                () -> new LinearRing(notClosed)
        );
        assertThat(exception.getMessage()).contains("must be closed");
    }

    @Test
    @DisplayName("GIVEN mutable source list WHEN constructing LinearRing THEN defensively copies points so mutation has no effect")
    void shouldDefensivelyCopyPoints() {
        // Given
        List<Point> source = new ArrayList<>(List.of(
                new Point(0, 0),
                new Point(1, 0),
                new Point(1, 1),
                new Point(0, 0)
        ));
        LinearRing ring = new LinearRing(source);

        // When
        source.clear();

        // Then
        assertThat(ring.points()).hasSize(4);
    }
}
