package com.wastecoder.partners.adapter.persistence;

import com.wastecoder.partners.application.port.out.PartnerRepository;
import com.wastecoder.partners.domain.Partner;
import com.wastecoder.partners.domain.PartnerId;
import com.wastecoder.partners.domain.exception.DocumentAlreadyRegisteredException;
import com.wastecoder.partners.domain.geo.Point;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.geo.GeoJsonPoint;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public class PartnerRepositoryImpl implements PartnerRepository {

    private final PartnerDocumentDatabase database;
    private final MongoTemplate mongoTemplate;

    public PartnerRepositoryImpl(PartnerDocumentDatabase database, MongoTemplate mongoTemplate) {
        this.database = database;
        this.mongoTemplate = mongoTemplate;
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

    @Override
    public Optional<Partner> findNearestCoveringPoint(Point point) {
        GeoJsonPoint geoPoint = new GeoJsonPoint(point.longitude(), point.latitude());

        Query query = new Query();
        query.addCriteria(new Criteria().andOperator(
                Criteria.where("coverageArea").intersects(geoPoint),
                Criteria.where("address").nearSphere(geoPoint)
        ));
        query.limit(1);

        PartnerDocument document = mongoTemplate.findOne(query, PartnerDocument.class);
        return Optional.ofNullable(document).map(PartnerDocumentMapper::fromDocumentToDomain);
    }
}
