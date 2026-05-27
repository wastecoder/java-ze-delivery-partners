package com.wastecoder.partners.adapter.seed;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.wastecoder.partners.adapter.seed.dto.SamplePartnersFile;
import com.wastecoder.partners.application.port.in.SeedPartnersUseCase;
import com.wastecoder.partners.application.viewmodel.SeedResult;
import com.wastecoder.partners.domain.Partner;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.io.InputStream;
import java.util.List;

@Component
@Profile("seed")
public class PartnerSeederRunner implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(PartnerSeederRunner.class);
    private static final String SEED_RESOURCE_PATH = "seed/sample-partners.json";

    private final SeedPartnersUseCase seedPartnersUseCase;
    private final ObjectMapper objectMapper;

    public PartnerSeederRunner(SeedPartnersUseCase seedPartnersUseCase, ObjectMapper objectMapper) {
        this.seedPartnersUseCase = seedPartnersUseCase;
        this.objectMapper = objectMapper;
    }

    @Override
    public void run(String... args) throws Exception {
        log.info("Seed profile active — loading partners from classpath:{}", SEED_RESOURCE_PATH);

        SamplePartnersFile file;
        try (InputStream in = new ClassPathResource(SEED_RESOURCE_PATH).getInputStream()) {
            file = objectMapper.readValue(in, SamplePartnersFile.class);
        }

        List<Partner> partners = file.partners().stream()
                .map(SamplePartnerJsonMapper::toPartner)
                .toList();

        SeedResult result = seedPartnersUseCase.execute(partners);
        log.info("Seed finished: requested={}, inserted={}, skipped={}",
                result.requested(), result.inserted(), result.skipped());
    }
}
