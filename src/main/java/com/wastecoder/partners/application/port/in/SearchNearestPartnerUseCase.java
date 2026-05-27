package com.wastecoder.partners.application.port.in;

import com.wastecoder.partners.domain.Partner;
import com.wastecoder.partners.domain.geo.Point;

public interface SearchNearestPartnerUseCase {

    Partner execute(Point point);
}
