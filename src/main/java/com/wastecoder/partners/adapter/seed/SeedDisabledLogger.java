package com.wastecoder.partners.adapter.seed;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component
@Profile("!seed")
public class SeedDisabledLogger implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(SeedDisabledLogger.class);

    @Override
    public void run(String... args) {
        log.info("Seed profile not active — initial data load skipped. "
                + "Activate with spring.profiles.active=seed to populate the database.");
    }
}
