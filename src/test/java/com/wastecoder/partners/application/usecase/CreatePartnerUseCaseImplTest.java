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
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class CreatePartnerUseCaseImplTest {

    private static ValidatorFactory validatorFactory;
    private static Validator validator;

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
        repository = mock(PartnerRepository.class);
        useCase = new CreatePartnerUseCaseImpl(repository, validator);
    }

    @Test
    void shouldGenerateIdValidateAndPersistPartner() {
        CreatePartnerCommand command = CreatePartnerCommandMother.aValidCommand();
        when(repository.save(any(Partner.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Partner result = useCase.execute(command);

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
    void shouldReturnPartnerProducedByRepository() {
        CreatePartnerCommand command = CreatePartnerCommandMother.aValidCommand();
        Partner saved = PartnerMother.aValidPartner();
        when(repository.save(any(Partner.class))).thenReturn(saved);

        Partner result = useCase.execute(command);

        assertThat(result).isSameAs(saved);
    }

    @Test
    void shouldThrowConstraintViolationExceptionAndNotPersistWhenCommandIsInvalid() {
        CreatePartnerCommand command = CreatePartnerCommandMother.aCommandWithBlankTradingName();

        assertThatThrownBy(() -> useCase.execute(command))
                .isInstanceOf(ConstraintViolationException.class)
                .satisfies(thrown -> {
                    ConstraintViolationException cve = (ConstraintViolationException) thrown;
                    assertThat(cve.getConstraintViolations())
                            .anySatisfy(v -> assertThat(v.getPropertyPath().toString()).isEqualTo("tradingName"));
                });

        verifyNoInteractions(repository);
    }

    @Test
    void shouldNotCallRepositoryWhenValidationFails() {
        CreatePartnerCommand command = CreatePartnerCommandMother.aCommandWithBlankTradingName();

        assertThatThrownBy(() -> useCase.execute(command))
                .isInstanceOf(ConstraintViolationException.class);

        verify(repository, never()).save(any());
    }
}
