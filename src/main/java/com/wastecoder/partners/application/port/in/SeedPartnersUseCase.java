package com.wastecoder.partners.application.port.in;

import com.wastecoder.partners.application.viewmodel.SeedResult;
import com.wastecoder.partners.domain.Partner;

import java.util.List;

public interface SeedPartnersUseCase {

    SeedResult execute(List<Partner> partners);
}
