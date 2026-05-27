package com.wastecoder.partners.application.port.out;

import com.wastecoder.partners.domain.Partner;
import com.wastecoder.partners.domain.PartnerId;
import com.wastecoder.partners.domain.geo.Point;

import java.util.Optional;

public interface PartnerRepository {

    Partner save(Partner partner);

    Optional<Partner> findById(PartnerId id);

    Optional<Partner> findNearestCoveringPoint(Point point);
}
