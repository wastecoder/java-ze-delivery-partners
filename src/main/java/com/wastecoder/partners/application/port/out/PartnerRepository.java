package com.wastecoder.partners.application.port.out;

import com.wastecoder.partners.domain.Partner;

public interface PartnerRepository {

    Partner save(Partner partner);
}
