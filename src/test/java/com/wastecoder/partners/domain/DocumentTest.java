package com.wastecoder.partners.domain;

import com.wastecoder.partners.domain.exception.InvalidDomainValueException;
import com.wastecoder.partners.testsupport.mother.DocumentMother;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class DocumentTest {

    @Test
    @DisplayName("GIVEN non-blank value WHEN constructing Document THEN does not throw and exposes the same value")
    void shouldConstructDocumentWithValidValue() {
        // Given
        String value = DocumentMother.DEFAULT_VALUE;

        // When
        Document document = Assertions.assertDoesNotThrow(() -> new Document(value));

        // Then
        assertThat(document.value()).isEqualTo(value);
    }

    @Test
    @DisplayName("GIVEN null value WHEN constructing Document THEN throws InvalidDomainValueException")
    void shouldRejectNullValue() {
        // When / Then
        InvalidDomainValueException exception = Assertions.assertThrows(
                InvalidDomainValueException.class,
                () -> new Document(null)
        );
        assertThat(exception.getMessage()).isEqualTo("Document value must not be blank");
    }

    @Test
    @DisplayName("GIVEN blank value WHEN constructing Document THEN throws InvalidDomainValueException")
    void shouldRejectBlankValue() {
        // When / Then
        InvalidDomainValueException exception = Assertions.assertThrows(
                InvalidDomainValueException.class,
                () -> new Document("   ")
        );
        assertThat(exception.getMessage()).isEqualTo("Document value must not be blank");
    }
}
