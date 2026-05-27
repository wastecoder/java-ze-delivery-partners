package com.wastecoder.partners.application.port.out;

import com.wastecoder.partners.domain.Partner;
import com.wastecoder.partners.domain.PartnerId;

import java.util.Optional;

public interface PartnerRepository {

    Partner save(Partner partner);

    Optional<Partner> findById(PartnerId id);
}
