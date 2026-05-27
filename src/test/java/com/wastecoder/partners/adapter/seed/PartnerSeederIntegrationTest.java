package com.wastecoder.partners.adapter.seed;

import com.wastecoder.partners.TestcontainersConfiguration;
import com.wastecoder.partners.adapter.persistence.PartnerDocument;
import com.wastecoder.partners.adapter.persistence.PartnerDocumentDatabase;
import com.wastecoder.partners.application.port.in.SeedPartnersUseCase;
import com.wastecoder.partners.application.viewmodel.SeedResult;
import com.wastecoder.partners.domain.Partner;
import com.wastecoder.partners.adapter.seed.dto.SamplePartnersFile;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.core.io.ClassPathResource;
import org.springframework.test.context.ActiveProfiles;

import java.io.InputStream;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("seed")
@Import(TestcontainersConfiguration.class)
class PartnerSeederIntegrationTest {

    @Autowired
    private PartnerDocumentDatabase database;

    @Autowired
    private PartnerSeederRunner runner;

    @Autowired
    private SeedPartnersUseCase seedPartnersUseCase;

    @Autowired
    private ObjectMapper objectMapper;

    @BeforeEach
    void resetCollection() {
        database.deleteAll();
    }

    @Test
    @DisplayName("GIVEN profile seed active WHEN the application starts THEN every partner from the sample file is persisted in MongoDB")
    void shouldSeedAllPartnersOnStartup() throws Exception {
        // When
        runner.run();

        // Then
        long count = database.count();
        assertThat(count).isPositive();
        assertThat(database.findById("1")).isPresent();
    }

    @Test
    @DisplayName("GIVEN the seeder already populated the collection WHEN executing the use case again THEN every partner is reported as skipped and no document is rewritten")
    void shouldReportEveryPartnerAsSkippedOnSecondRun() throws Exception {
        // Given
        runner.run();
        long countAfterFirstRun = database.count();
        Optional<PartnerDocument> partnerOneBefore = database.findById("1");
        assertThat(partnerOneBefore).isPresent();

        List<Partner> partners = loadPartnersFromClasspath();
        database.findById("1").ifPresent(p -> {
            p.setTradingName("Sentinel — must not be overwritten");
            database.save(p);
        });

        // When
        SeedResult result = seedPartnersUseCase.execute(partners);

        // Then
        assertThat(result.requested()).isEqualTo(partners.size());
        assertThat(result.inserted()).isZero();
        assertThat(result.skipped()).isEqualTo(partners.size());
        assertThat(database.count()).isEqualTo(countAfterFirstRun);
        assertThat(database.findById("1"))
                .get()
                .extracting(PartnerDocument::getTradingName)
                .isEqualTo("Sentinel — must not be overwritten");
    }

    private List<Partner> loadPartnersFromClasspath() throws Exception {
        try (InputStream in = new ClassPathResource("seed/sample-partners.json").getInputStream()) {
            SamplePartnersFile file = objectMapper.readValue(in, SamplePartnersFile.class);
            return file.partners().stream()
                    .map(SamplePartnerJsonMapper::toPartner)
                    .toList();
        }
    }
}
