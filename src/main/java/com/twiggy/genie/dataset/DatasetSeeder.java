package com.twiggy.genie.dataset;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ExitCodeGenerator;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component
@Profile("seed")
@RequiredArgsConstructor
@Slf4j
public class DatasetSeeder implements ApplicationRunner, ExitCodeGenerator {

    private final DatasetImportService datasetImportService;
    private int exitCode;

    @Override
    public void run(ApplicationArguments args) {
        log.info("Running dataset seeder...");
        try {
            datasetImportService.importDatasets();
            exitCode = 0;
            log.info("Dataset seeding completed.");
        } catch (RuntimeException e) {
            exitCode = 1;
            log.error("Dataset seeding failed", e);
            throw e;
        }
    }

    @Override
    public int getExitCode() {
        return exitCode;
    }
}