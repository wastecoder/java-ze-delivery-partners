package com.wastecoder.partners.adapter.persistence;

import com.wastecoder.partners.TestcontainersConfiguration;
import com.wastecoder.partners.application.port.out.PartnerRepository;
import com.wastecoder.partners.domain.Partner;
import com.wastecoder.partners.domain.exception.DocumentAlreadyRegisteredException;
import com.wastecoder.partners.testsupport.mother.DocumentMother;
import com.wastecoder.partners.testsupport.mother.PartnerMother;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

@SpringBootTest
@Import(TestcontainersConfiguration.class)
class PartnerRepositoryImplIntegrationTest {

    @Autowired
    private PartnerRepository repository;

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
}
