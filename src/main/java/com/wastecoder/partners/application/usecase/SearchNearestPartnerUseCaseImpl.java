package com.wastecoder.partners.application.usecase;

import com.wastecoder.partners.application.port.in.SearchNearestPartnerUseCase;
import com.wastecoder.partners.application.port.out.PartnerRepository;
import com.wastecoder.partners.domain.Partner;
import com.wastecoder.partners.domain.exception.NoPartnerCoversPointException;
import com.wastecoder.partners.domain.geo.Point;
import org.springframework.stereotype.Service;

@Service
public class SearchNearestPartnerUseCaseImpl implements SearchNearestPartnerUseCase {

    private final PartnerRepository repository;

    public SearchNearestPartnerUseCaseImpl(PartnerRepository repository) {
        this.repository = repository;
    }

    @Override
    public Partner execute(Point point) {
        return repository.findNearestCoveringPoint(point)
                .orElseThrow(() -> new NoPartnerCoversPointException(point.longitude(), point.latitude()));
    }
}
