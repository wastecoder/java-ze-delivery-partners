package com.wastecoder.partners.application.usecase;

import com.wastecoder.partners.application.port.out.PartnerRepository;
import com.wastecoder.partners.application.viewmodel.CreatePartnerCommand;
import com.wastecoder.partners.domain.Partner;
import com.wastecoder.partners.testsupport.mother.CreatePartnerCommandMother;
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
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CreatePartnerUseCaseImplTest {

    private static ValidatorFactory validatorFactory;
    private static Validator validator;

    @Mock
    private PartnerRepository repository;

    private CreatePartnerUseCaseImpl useCase;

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
        useCase = new CreatePartnerUseCaseImpl(repository, validator);
    }

    @Test
    @DisplayName("GIVEN valid command WHEN executing create-partner THEN generates UUID id, propagates command fields and persists the partner")
    void shouldGenerateIdValidateAndPersistPartner() {
        // Given
        CreatePartnerCommand command = CreatePartnerCommandMother.aValidCommand();
        when(repository.save(any(Partner.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // When
        Partner result = Assertions.assertDoesNotThrow(() -> useCase.execute(command));

        // Then
        ArgumentCaptor<Partner> captor = ArgumentCaptor.forClass(Partner.class);
        verify(repository).save(captor.capture());
        Partner persisted = captor.getValue();

        assertThat(persisted.id()).isNotNull();
        assertThat(persisted.id().value()).isNotBlank();
        UUID.fromString(persisted.id().value());
        assertThat(persisted.tradingName()).isEqualTo(PartnerMother.DEFAULT_TRADING_NAME);
        assertThat(persisted.ownerName()).isEqualTo(PartnerMother.DEFAULT_OWNER_NAME);
        assertThat(persisted.document()).isEqualTo(command.document());
        assertThat(persisted.coverageArea()).isEqualTo(command.coverageArea());
        assertThat(persisted.address()).isEqualTo(command.address());

        assertThat(result).isSameAs(persisted);
    }

    @Test
    @DisplayName("GIVEN repository returns a different Partner instance WHEN executing create-partner THEN returns the Partner produced by the repository")
    void shouldReturnPartnerProducedByRepository() {
        // Given
        CreatePartnerCommand command = CreatePartnerCommandMother.aValidCommand();
        Partner saved = PartnerMother.aValidPartner();
        when(repository.save(any(Partner.class))).thenReturn(saved);

        // When
        Partner result = Assertions.assertDoesNotThrow(() -> useCase.execute(command));

        // Then
        assertThat(result).isSameAs(saved);
    }

    @Test
    @DisplayName("GIVEN command with blank tradingName WHEN executing create-partner THEN throws ConstraintViolationException on tradingName and skips repository.save")
    void shouldThrowConstraintViolationAndNotPersistWhenCommandIsInvalid() {
        // Given
        CreatePartnerCommand command = CreatePartnerCommandMother.aCommandWithBlankTradingName();

        // When / Then
        ConstraintViolationException exception = Assertions.assertThrows(
                ConstraintViolationException.class,
                () -> useCase.execute(command)
        );
        assertThat(exception.getConstraintViolations())
                .anySatisfy(v -> assertThat(v.getPropertyPath().toString()).isEqualTo("tradingName"));
        verify(repository, never()).save(any());
    }

    @Test
    @DisplayName("GIVEN command with blank ownerName WHEN executing create-partner THEN throws ConstraintViolationException on ownerName and skips repository.save")
    void shouldThrowConstraintViolationAndNotPersistWhenOwnerNameIsBlank() {
        // Given
        CreatePartnerCommand command = CreatePartnerCommandMother.aCommandWithBlankOwnerName();

        // When / Then
        ConstraintViolationException exception = Assertions.assertThrows(
                ConstraintViolationException.class,
                () -> useCase.execute(command)
        );
        assertThat(exception.getConstraintViolations())
                .anySatisfy(v -> assertThat(v.getPropertyPath().toString()).isEqualTo("ownerName"));
        verify(repository, never()).save(any());
    }

    @Test
    @DisplayName("GIVEN command with null document WHEN executing create-partner THEN throws ConstraintViolationException on document and skips repository.save")
    void shouldThrowConstraintViolationAndNotPersistWhenDocumentIsNull() {
        // Given
        CreatePartnerCommand command = CreatePartnerCommandMother.aCommandWithNullDocument();

        // When / Then
        ConstraintViolationException exception = Assertions.assertThrows(
                ConstraintViolationException.class,
                () -> useCase.execute(command)
        );
        assertThat(exception.getConstraintViolations())
                .anySatisfy(v -> assertThat(v.getPropertyPath().toString()).isEqualTo("document"));
        verify(repository, never()).save(any());
    }
}
