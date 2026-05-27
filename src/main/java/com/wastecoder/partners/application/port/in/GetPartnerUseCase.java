package com.wastecoder.partners.application.port.in;

import com.wastecoder.partners.domain.Partner;
import com.wastecoder.partners.domain.PartnerId;

public interface GetPartnerUseCase {

    Partner execute(PartnerId id);
}
