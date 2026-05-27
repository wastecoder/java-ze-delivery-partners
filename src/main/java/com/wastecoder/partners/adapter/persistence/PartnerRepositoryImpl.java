package com.wastecoder.partners.adapter.persistence;

import com.wastecoder.partners.application.port.out.PartnerRepository;
import com.wastecoder.partners.domain.Partner;
import com.wastecoder.partners.domain.PartnerId;
import com.wastecoder.partners.domain.exception.DocumentAlreadyRegisteredException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public class PartnerRepositoryImpl implements PartnerRepository {

    private final PartnerDocumentDatabase database;

    public PartnerRepositoryImpl(PartnerDocumentDatabase database) {
        this.database = database;
    }

    @Override
    public Partner save(Partner partner) {
        try {
            PartnerDocument saved = database.save(PartnerDocumentMapper.fromDomainToDocument(partner));
            return PartnerDocumentMapper.fromDocumentToDomain(saved);
        } catch (DuplicateKeyException ex) {
            throw new DocumentAlreadyRegisteredException(partner.document().value(), ex);
        }
    }

    @Override
    public Optional<Partner> findById(PartnerId id) {
        return database.findById(id.value())
                .map(PartnerDocumentMapper::fromDocumentToDomain);
    }
}
