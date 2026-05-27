package com.wastecoder.partners.adapter.persistence;

import com.wastecoder.partners.application.port.out.PartnerRepository;
import com.wastecoder.partners.domain.Partner;
import org.springframework.stereotype.Repository;

// Stub for Spring wiring while PROGRESS.md item 10 (MongoDB adapter) is not implemented.
@Repository
public class PartnerRepositoryImpl implements PartnerRepository {

    @Override
    public Partner save(Partner partner) {
        throw new UnsupportedOperationException(
                "Not implemented yet - see PROGRESS.md item 10");
    }
}
