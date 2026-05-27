package com.wastecoder.partners.adapter.persistence;

import com.wastecoder.partners.domain.Partner;
import com.wastecoder.partners.domain.PartnerId;
import com.wastecoder.partners.domain.exception.DocumentAlreadyRegisteredException;
import com.wastecoder.partners.testsupport.mother.DocumentMother;
import com.wastecoder.partners.testsupport.mother.PartnerDocumentMother;
import com.wastecoder.partners.testsupport.mother.PartnerIdMother;
import com.wastecoder.partners.testsupport.mother.PartnerMother;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DuplicateKeyException;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PartnerRepositoryImplTest {

    @Mock
    private PartnerDocumentDatabase database;

    @InjectMocks
    private PartnerRepositoryImpl sut;

    @Test
    @DisplayName("GIVEN a valid partner WHEN save THEN delegates to database and returns mapped domain")
    void shouldDelegateToDatabaseAndReturnMappedDomain() {
        // Given
        Partner partner = PartnerMother.aValidPartner();
        when(database.save(any(PartnerDocument.class)))
                .thenReturn(PartnerDocumentMother.aValidPartnerDocument());

        // When
        Partner saved = assertDoesNotThrow(() -> sut.save(partner));

        // Then
        assertThat(saved.id().value()).isEqualTo(PartnerIdMother.DEFAULT_VALUE);
        assertThat(saved.document().value()).isEqualTo(DocumentMother.DEFAULT_VALUE);
        assertThat(saved.tradingName()).isEqualTo(PartnerMother.DEFAULT_TRADING_NAME);
    }

    @Test
    @DisplayName("GIVEN duplicate document WHEN save THEN throws DocumentAlreadyRegisteredException preserving cause")
    void shouldTranslateDuplicateKeyExceptionToDomainException() {
        // Given
        Partner partner = PartnerMother.aValidPartner();
        DuplicateKeyException duplicate = new DuplicateKeyException("E11000 duplicate key");
        when(database.save(any(PartnerDocument.class))).thenThrow(duplicate);

        // When
        DocumentAlreadyRegisteredException ex = assertThrows(
                DocumentAlreadyRegisteredException.class,
                () -> sut.save(partner)
        );

        // Then
        assertThat(ex.document()).isEqualTo(DocumentMother.DEFAULT_VALUE);
        assertThat(ex.getMessage()).contains(DocumentMother.DEFAULT_VALUE);
        assertThat(ex.getCause()).isSameAs(duplicate);
    }

    @Test
    @DisplayName("GIVEN database returns a document WHEN findById THEN returns mapped domain partner")
    void shouldReturnMappedPartnerWhenDatabaseFindsDocument() {
        // Given
        PartnerId id = PartnerIdMother.aValidPartnerId();
        when(database.findById(PartnerIdMother.DEFAULT_VALUE))
                .thenReturn(Optional.of(PartnerDocumentMother.aValidPartnerDocument()));

        // When
        Optional<Partner> result = assertDoesNotThrow(() -> sut.findById(id));

        // Then
        assertThat(result).isPresent();
        Partner partner = result.get();
        assertThat(partner.id().value()).isEqualTo(PartnerIdMother.DEFAULT_VALUE);
        assertThat(partner.document().value()).isEqualTo(DocumentMother.DEFAULT_VALUE);
        assertThat(partner.tradingName()).isEqualTo(PartnerMother.DEFAULT_TRADING_NAME);
    }

    @Test
    @DisplayName("GIVEN database returns empty WHEN findById THEN returns empty Optional without throwing")
    void shouldReturnEmptyWhenDatabaseHasNoDocument() {
        // Given
        PartnerId id = PartnerIdMother.aValidPartnerId();
        when(database.findById(PartnerIdMother.DEFAULT_VALUE)).thenReturn(Optional.empty());

        // When
        Optional<Partner> result = assertDoesNotThrow(() -> sut.findById(id));

        // Then
        assertThat(result).isEmpty();
    }
}
