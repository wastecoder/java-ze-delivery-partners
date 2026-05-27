package com.wastecoder.partners.application.usecase;

import com.wastecoder.partners.application.port.in.GetPartnerUseCase;
import com.wastecoder.partners.application.port.out.PartnerRepository;
import com.wastecoder.partners.domain.Partner;
import com.wastecoder.partners.domain.PartnerId;
import com.wastecoder.partners.domain.exception.PartnerNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class GetPartnerUseCaseImpl implements GetPartnerUseCase {

    private final PartnerRepository repository;

    public GetPartnerUseCaseImpl(PartnerRepository repository) {
        this.repository = repository;
    }

    @Override
    public Partner execute(PartnerId id) {
        return repository.findById(id)
                .orElseThrow(() -> new PartnerNotFoundException(id.value()));
    }
}
