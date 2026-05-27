package com.wastecoder.partners.application.usecase;

import com.wastecoder.partners.application.port.out.PartnerRepository;
import com.wastecoder.partners.application.viewmodel.SeedResult;
import com.wastecoder.partners.domain.Partner;
import com.wastecoder.partners.domain.exception.DocumentAlreadyRegisteredException;
import com.wastecoder.partners.testsupport.mother.PartnerMother;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SeedPartnersUseCaseImplTest {

    private static ValidatorFactory validatorFactory;
    private static Validator validator;

    @Mock
    private PartnerRepository repository;

    private SeedPartnersUseCaseImpl useCase;

    @BeforeAll
    static void initValidator() {
        validatorFactory = Validation.buildDefaultValidatorFactory();
        validator = validatorFactory.getValidator();
    }

    @AfterAll
    static void closeValidator() {
        validatorFactory.close();
    }

    @BeforeEach
    void setUp() {
        useCase = new SeedPartnersUseCaseImpl(repository, validator);
    }

    @Test
    @DisplayName("GIVEN list of valid partners WHEN executing seed THEN persists all and returns inserted equal to size with skipped zero")
    void shouldPersistAllValidPartners() {
        // Given
        Partner first = PartnerMother.aValidPartner();
        Partner second = PartnerMother.aPartnerCoveringOriginWithNearbyAddress();
        when(repository.save(any(Partner.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // When
        SeedResult result = Assertions.assertDoesNotThrow(() -> useCase.execute(List.of(first, second)));

        // Then
        verify(repository).save(first);
        verify(repository).save(second);
        assertThat(result.requested()).isEqualTo(2);
        assertThat(result.inserted()).isEqualTo(2);
        assertThat(result.skipped()).isZero();
    }

    @Test
    @DisplayName("GIVEN a partner whose id is already present WHEN executing seed THEN skips it without calling save and persists the rest")
    void shouldSkipPartnersWhoseIdAlreadyExists() {
        // Given
        Partner alreadyPresent = PartnerMother.aValidPartner();
        Partner fresh = PartnerMother.aPartnerCoveringOriginWithNearbyAddress();
        when(repository.findById(alreadyPresent.id())).thenReturn(Optional.of(alreadyPresent));
        when(repository.save(fresh)).thenReturn(fresh);

        // When
        SeedResult result = Assertions.assertDoesNotThrow(() -> useCase.execute(List.of(alreadyPresent, fresh)));

        // Then
        verify(repository, never()).save(alreadyPresent);
        verify(repository).save(fresh);
        assertThat(result.requested()).isEqualTo(2);
        assertThat(result.inserted()).isEqualTo(1);
        assertThat(result.skipped()).isEqualTo(1);
    }

    @Test
    @DisplayName("GIVEN a partner whose document is already registered under a different id WHEN executing seed THEN skips it on the DocumentAlreadyRegisteredException")
    void shouldSkipPartnersWithDuplicateDocumentAndContinue() {
        // Given
        Partner duplicate = PartnerMother.aValidPartner();
        Partner fresh = PartnerMother.aPartnerCoveringOriginWithNearbyAddress();
        when(repository.save(duplicate))
                .thenThrow(new DocumentAlreadyRegisteredException(duplicate.document().value(), new RuntimeException()));
        when(repository.save(fresh)).thenReturn(fresh);

        // When
        SeedResult result = Assertions.assertDoesNotThrow(() -> useCase.execute(List.of(duplicate, fresh)));

        // Then
        verify(repository, times(2)).save(any(Partner.class));
        assertThat(result.requested()).isEqualTo(2);
        assertThat(result.inserted()).isEqualTo(1);
        assertThat(result.skipped()).isEqualTo(1);
    }

    @Test
    @DisplayName("GIVEN a partner violating Bean Validation WHEN executing seed THEN throws ConstraintViolationException and does not call the repository")
    void shouldPropagateConstraintViolationAndSkipRepository() {
        // Given
        Partner invalid = new Partner(
                PartnerMother.aValidPartner().id(),
                "  ",
                PartnerMother.DEFAULT_OWNER_NAME,
                PartnerMother.aValidPartner().document(),
                PartnerMother.aValidPartner().coverageArea(),
                PartnerMother.aValidPartner().address()
        );

        // When / Then
        ConstraintViolationException exception = Assertions.assertThrows(
                ConstraintViolationException.class,
                () -> useCase.execute(List.of(invalid))
        );
        assertThat(exception.getConstraintViolations())
                .anySatisfy(v -> assertThat(v.getPropertyPath().toString()).isEqualTo("tradingName"));
        verify(repository, never()).save(any());
    }

    @Test
    @DisplayName("GIVEN empty list WHEN executing seed THEN returns a SeedResult with zeros and does not touch the repository")
    void shouldReturnZerosForEmptyInput() {
        // When
        SeedResult result = Assertions.assertDoesNotThrow(() -> useCase.execute(List.of()));

        // Then
        verify(repository, never()).save(any());
        assertThat(result.requested()).isZero();
        assertThat(result.inserted()).isZero();
        assertThat(result.skipped()).isZero();
    }
}
