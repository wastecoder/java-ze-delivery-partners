package com.wastecoder.partners.adapter.config.mongock.migrations;

import io.mongock.api.annotations.ChangeUnit;
import io.mongock.api.annotations.Execution;
import io.mongock.api.annotations.RollbackExecution;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.index.GeoSpatialIndexType;
import org.springframework.data.mongodb.core.index.GeospatialIndex;
import org.springframework.data.mongodb.core.index.Index;
import org.springframework.data.mongodb.core.index.IndexOperations;

@ChangeUnit(id = "create-partner-indexes", order = "001", author = "pedro")
public class V001__CreatePartnerIndexes {

    private static final String PARTNERS_COLLECTION = "partners";

    private static final String COVERAGE_AREA_INDEX = "coverageArea_2dsphere";
    private static final String ADDRESS_INDEX = "address_2dsphere";
    private static final String DOCUMENT_INDEX = "document_unique";

    private final MongoTemplate mongoTemplate;

    public V001__CreatePartnerIndexes(MongoTemplate mongoTemplate) {
        this.mongoTemplate = mongoTemplate;
    }

    @Execution
    public void execute() {
        IndexOperations indexOps = mongoTemplate.indexOps(PARTNERS_COLLECTION);

        indexOps.createIndex(
                new GeospatialIndex("coverageArea")
                        .typed(GeoSpatialIndexType.GEO_2DSPHERE)
                        .named(COVERAGE_AREA_INDEX)
        );

        indexOps.createIndex(
                new GeospatialIndex("address")
                        .typed(GeoSpatialIndexType.GEO_2DSPHERE)
                        .named(ADDRESS_INDEX)
        );

        indexOps.createIndex(
                new Index()
                        .on("document", Sort.Direction.ASC)
                        .unique()
                        .named(DOCUMENT_INDEX)
        );
    }

    @RollbackExecution
    public void rollback() {
        IndexOperations indexOps = mongoTemplate.indexOps(PARTNERS_COLLECTION);
        indexOps.dropIndex(COVERAGE_AREA_INDEX);
        indexOps.dropIndex(ADDRESS_INDEX);
        indexOps.dropIndex(DOCUMENT_INDEX);
    }
}
