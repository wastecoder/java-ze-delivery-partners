package com.wastecoder.partners.application.usecase;

import com.wastecoder.partners.application.port.in.SeedPartnersUseCase;
import com.wastecoder.partners.application.port.out.PartnerRepository;
import com.wastecoder.partners.application.viewmodel.SeedResult;
import com.wastecoder.partners.domain.Partner;
import com.wastecoder.partners.domain.exception.DocumentAlreadyRegisteredException;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Validator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;

@Service
public class SeedPartnersUseCaseImpl implements SeedPartnersUseCase {

    private static final Logger log = LoggerFactory.getLogger(SeedPartnersUseCaseImpl.class);

    private final PartnerRepository repository;
    private final Validator validator;

    public SeedPartnersUseCaseImpl(PartnerRepository repository, Validator validator) {
        this.repository = repository;
        this.validator = validator;
    }

    @Override
    public SeedResult execute(List<Partner> partners) {
        int inserted = 0;
        int skipped = 0;

        for (Partner partner : partners) {
            ensureValid(partner);
            if (repository.findById(partner.id()).isPresent()) {
                log.info("Skipping partner {}: id already present", partner.id().value());
                skipped++;
                continue;
            }
            try {
                repository.save(partner);
                inserted++;
            } catch (DocumentAlreadyRegisteredException ex) {
                log.info("Skipping partner {}: document {} already registered",
                        partner.id().value(), ex.document());
                skipped++;
            }
        }

        return new SeedResult(partners.size(), inserted, skipped);
    }

    private void ensureValid(Partner partner) {
        Set<ConstraintViolation<Partner>> violations = validator.validate(partner);
        if (!violations.isEmpty()) {
            throw new ConstraintViolationException(violations);
        }
    }
}
