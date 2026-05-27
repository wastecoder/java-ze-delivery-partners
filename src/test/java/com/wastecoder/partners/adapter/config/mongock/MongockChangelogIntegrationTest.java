package com.wastecoder.partners.adapter.config.mongock;

import com.wastecoder.partners.TestcontainersConfiguration;
import org.bson.Document;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.mongodb.core.MongoTemplate;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Import(TestcontainersConfiguration.class)
class MongockChangelogIntegrationTest {

    private static final String PARTNERS_COLLECTION = "partners";

    @Autowired
    private MongoTemplate mongoTemplate;

    @Test
    void shouldCreatePartnerIndexesViaMongock() {
        List<Document> indexes = mongoTemplate.getCollection(PARTNERS_COLLECTION)
                .listIndexes()
                .into(new ArrayList<>());

        assertThat(indexes).hasSize(4);

        Document coverageAreaIndex = findIndex(indexes, "coverageArea_2dsphere");
        assertThat(coverageAreaIndex.get("key", Document.class))
                .containsEntry("coverageArea", "2dsphere");

        Document addressIndex = findIndex(indexes, "address_2dsphere");
        assertThat(addressIndex.get("key", Document.class))
                .containsEntry("address", "2dsphere");

        Document documentIndex = findIndex(indexes, "document_unique");
        assertThat(documentIndex.get("key", Document.class))
                .containsEntry("document", 1);
        assertThat(documentIndex.getBoolean("unique")).isTrue();
    }

    private static Document findIndex(List<Document> indexes, String name) {
        return indexes.stream()
                .filter(index -> name.equals(index.getString("name")))
                .findFirst()
                .orElseThrow(() -> new AssertionError("Index not found: " + name));
    }
}
