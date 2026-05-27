package com.wastecoder.partners.application.usecase;

import com.wastecoder.partners.application.port.in.CreatePartnerUseCase;
import com.wastecoder.partners.application.port.out.PartnerRepository;
import com.wastecoder.partners.application.viewmodel.CreatePartnerCommand;
import com.wastecoder.partners.domain.Partner;
import com.wastecoder.partners.domain.PartnerId;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Validator;
import org.springframework.stereotype.Service;

import java.util.Set;
import java.util.UUID;

@Service
public class CreatePartnerUseCaseImpl implements CreatePartnerUseCase {

    private final PartnerRepository repository;
    private final Validator validator;

    public CreatePartnerUseCaseImpl(PartnerRepository repository, Validator validator) {
        this.repository = repository;
        this.validator = validator;
    }

    @Override
    public Partner execute(CreatePartnerCommand command) {
        Partner partner = command.toPartner(new PartnerId(UUID.randomUUID().toString()));
        ensureValid(partner);
        return repository.save(partner);
    }

    private void ensureValid(Partner partner) {
        Set<ConstraintViolation<Partner>> violations = validator.validate(partner);
        if (!violations.isEmpty()) {
            throw new ConstraintViolationException(violations);
        }
    }
}
