package com.wastecoder.partners.application.port.in;

import com.wastecoder.partners.application.viewmodel.CreatePartnerCommand;
import com.wastecoder.partners.domain.Partner;

public interface CreatePartnerUseCase {

    Partner execute(CreatePartnerCommand command);
}
