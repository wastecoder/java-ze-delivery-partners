package com.wastecoder.partners.domain;

import com.wastecoder.partners.domain.exception.InvalidDomainValueException;
import com.wastecoder.partners.testsupport.mother.PartnerIdMother;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class PartnerIdTest {

    @Test
    @DisplayName("GIVEN non-blank value WHEN constructing PartnerId THEN does not throw and exposes the same value")
    void shouldConstructPartnerIdWithValidValue() {
        // Given
        String value = PartnerIdMother.DEFAULT_VALUE;

        // When
        PartnerId id = Assertions.assertDoesNotThrow(() -> new PartnerId(value));

        // Then
        assertThat(id.value()).isEqualTo(value);
    }

    @Test
    @DisplayName("GIVEN null value WHEN constructing PartnerId THEN throws InvalidDomainValueException")
    void shouldRejectNullValue() {
        // When / Then
        InvalidDomainValueException exception = Assertions.assertThrows(
                InvalidDomainValueException.class,
                () -> new PartnerId(null)
        );
        assertThat(exception.getMessage()).isEqualTo("PartnerId value must not be blank");
    }

    @Test
    @DisplayName("GIVEN blank value WHEN constructing PartnerId THEN throws InvalidDomainValueException")
    void shouldRejectBlankValue() {
        // When / Then
        InvalidDomainValueException exception = Assertions.assertThrows(
                InvalidDomainValueException.class,
                () -> new PartnerId("   ")
        );
        assertThat(exception.getMessage()).isEqualTo("PartnerId value must not be blank");
    }
}
