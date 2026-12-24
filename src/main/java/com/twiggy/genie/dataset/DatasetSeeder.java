package com.twiggy.genie.dataset;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class DatasetSeeder implements ApplicationRunner {

    private final DatasetImportService datasetImportService;

    @Override
    public void run(ApplicationArguments args) {
        log.info("Running dataset seeder...");
        try {
            datasetImportService.importDatasets();
            log.info("Dataset seeding completed.");
        } catch (RuntimeException e) {
            log.error("Dataset seeding failed", e);
            throw e;
        }
    }
}