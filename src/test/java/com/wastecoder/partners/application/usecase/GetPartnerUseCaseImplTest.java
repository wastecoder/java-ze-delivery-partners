package com.wastecoder.partners.application.usecase;

import com.wastecoder.partners.application.port.out.PartnerRepository;
import com.wastecoder.partners.domain.Partner;
import com.wastecoder.partners.domain.PartnerId;
import com.wastecoder.partners.domain.exception.PartnerNotFoundException;
import com.wastecoder.partners.testsupport.mother.PartnerIdMother;
import com.wastecoder.partners.testsupport.mother.PartnerMother;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GetPartnerUseCaseImplTest {

    @Mock
    private PartnerRepository repository;

    private GetPartnerUseCaseImpl useCase;

    @BeforeEach
    void setUp() {
        useCase = new GetPartnerUseCaseImpl(repository);
    }

    @Test
    @DisplayName("GIVEN repository contains partner WHEN executing get-partner THEN returns the partner produced by the repository")
    void shouldReturnPartnerProducedByRepository() {
        // Given
        PartnerId id = PartnerIdMother.aValidPartnerId();
        Partner stored = PartnerMother.aValidPartner();
        when(repository.findById(id)).thenReturn(Optional.of(stored));

        // When
        Partner result = Assertions.assertDoesNotThrow(() -> useCase.execute(id));

        // Then
        assertThat(result).isSameAs(stored);
    }

    @Test
    @DisplayName("GIVEN repository has no partner with id WHEN executing get-partner THEN throws PartnerNotFoundException carrying the id")
    void shouldThrowPartnerNotFoundWhenRepositoryReturnsEmpty() {
        // Given
        PartnerId id = PartnerIdMother.aValidPartnerId();
        when(repository.findById(id)).thenReturn(Optional.empty());

        // When / Then
        PartnerNotFoundException exception = Assertions.assertThrows(
                PartnerNotFoundException.class,
                () -> useCase.execute(id)
        );
        assertThat(exception.partnerId()).isEqualTo(PartnerIdMother.DEFAULT_VALUE);
    }
}
