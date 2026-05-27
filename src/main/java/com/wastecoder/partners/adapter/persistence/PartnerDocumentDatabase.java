package com.wastecoder.partners.adapter.persistence;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PartnerDocumentDatabase extends MongoRepository<PartnerDocument, String> {
}
