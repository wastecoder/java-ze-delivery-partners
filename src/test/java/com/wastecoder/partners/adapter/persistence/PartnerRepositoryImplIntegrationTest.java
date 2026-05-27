package com.wastecoder.partners.adapter.persistence;

import com.wastecoder.partners.TestcontainersConfiguration;
import com.wastecoder.partners.application.port.out.PartnerRepository;
import com.wastecoder.partners.domain.Partner;
import com.wastecoder.partners.domain.PartnerId;
import com.wastecoder.partners.domain.exception.DocumentAlreadyRegisteredException;
import com.wastecoder.partners.testsupport.mother.DocumentMother;
import com.wastecoder.partners.testsupport.mother.PartnerIdMother;
import com.wastecoder.partners.testsupport.mother.PartnerMother;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

@SpringBootTest
@Import(TestcontainersConfiguration.class)
class PartnerRepositoryImplIntegrationTest {

    @Autowired
    private PartnerRepository repository;

    @Autowired
    private PartnerDocumentDatabase database;

    @BeforeEach
    void setUp() {
        database.deleteAll();
    }

    @Test
    @DisplayName("GIVEN two partners with the same document WHEN saving the second THEN throws DocumentAlreadyRegisteredException")
    void shouldRejectDuplicateDocumentOnSave() {
        // Given
        Partner first = PartnerMother.aValidPartner();
        Partner second = PartnerMother.aPartnerWithOtherIdAndSameDocument();

        // When / Then
        assertDoesNotThrow(() -> repository.save(first));

        DocumentAlreadyRegisteredException ex = assertThrows(
                DocumentAlreadyRegisteredException.class,
                () -> repository.save(second)
        );

        assertThat(ex.document()).isEqualTo(DocumentMother.DEFAULT_VALUE);
        assertThat(ex.getMessage()).contains(DocumentMother.DEFAULT_VALUE);
    }

    @Test
    @DisplayName("GIVEN a persisted partner WHEN findById THEN returns the same partner round-tripped through MongoDB")
    void shouldReturnPersistedPartnerOnFindById() {
        // Given
        Partner persisted = assertDoesNotThrow(() -> repository.save(PartnerMother.aValidPartner()));

        // When
        Optional<Partner> found = assertDoesNotThrow(() -> repository.findById(persisted.id()));

        // Then
        assertThat(found).isPresent();
        Partner partner = found.get();
        assertThat(partner.id().value()).isEqualTo(persisted.id().value());
        assertThat(partner.tradingName()).isEqualTo(PartnerMother.DEFAULT_TRADING_NAME);
        assertThat(partner.ownerName()).isEqualTo(PartnerMother.DEFAULT_OWNER_NAME);
        assertThat(partner.document().value()).isEqualTo(DocumentMother.DEFAULT_VALUE);
        assertThat(partner.address()).isEqualTo(persisted.address());
        assertThat(partner.coverageArea()).isEqualTo(persisted.coverageArea());
    }

    @Test
    @DisplayName("GIVEN no partner persisted with the given id WHEN findById THEN returns empty Optional")
    void shouldReturnEmptyWhenFindByIdHasNoMatch() {
        // Given
        PartnerId unknown = new PartnerId(PartnerIdMother.DEFAULT_VALUE);

        // When
        Optional<Partner> found = assertDoesNotThrow(() -> repository.findById(unknown));

        // Then
        assertThat(found).isEmpty();
    }
}
