package com.wastecoder.partners.adapter.persistence;

import com.wastecoder.partners.application.port.out.PartnerRepository;
import com.wastecoder.partners.domain.Partner;
import org.springframework.stereotype.Repository;

@Repository
public class PartnerRepositoryImpl implements PartnerRepository {

    private final PartnerDocumentDatabase database;

    public PartnerRepositoryImpl(PartnerDocumentDatabase database) {
        this.database = database;
    }

    @Override
    public Partner save(Partner partner) {
        PartnerDocument saved = database.save(PartnerDocumentMapper.fromDomainToDocument(partner));
        return PartnerDocumentMapper.fromDocumentToDomain(saved);
    }
}
