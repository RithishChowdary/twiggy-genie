package com.twiggy.genie.dataset;

import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.boot.ApplicationArguments;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

class DatasetSeederProfileTest {

    @Test
    void normalProfileDoesNotCreateSeeder() {
        DatasetImportService importer = Mockito.mock(DatasetImportService.class);
        try (AnnotationConfigApplicationContext context = new AnnotationConfigApplicationContext()) {
            context.registerBean(DatasetImportService.class, () -> importer);
            context.register(DatasetSeeder.class);
            context.refresh();

            assertFalse(context.containsBean("datasetSeeder"));
            Mockito.verifyNoInteractions(importer);
        }
    }

    @Test
    void seedProfileCreatesAndExecutesSeeder() {
        DatasetImportService importer = Mockito.mock(DatasetImportService.class);
        try (AnnotationConfigApplicationContext context = new AnnotationConfigApplicationContext()) {
            context.getEnvironment().setActiveProfiles("seed");
            context.registerBean(DatasetImportService.class, () -> importer);
            context.register(DatasetSeeder.class);
            context.refresh();

            DatasetSeeder seeder = context.getBean(DatasetSeeder.class);
            seeder.run(Mockito.mock(ApplicationArguments.class));

            Mockito.verify(importer).importDatasets();
            assertEquals(0, seeder.getExitCode());
        }
    }

    @Test
    void seedFailureReturnsNonZeroExitCode() {
        DatasetImportService importer = Mockito.mock(DatasetImportService.class);
        Mockito.doThrow(new IllegalStateException("import failed"))
                .when(importer).importDatasets();

        try (AnnotationConfigApplicationContext context = new AnnotationConfigApplicationContext()) {
            context.getEnvironment().setActiveProfiles("seed");
            context.registerBean(DatasetImportService.class, () -> importer);
            context.register(DatasetSeeder.class);
            context.refresh();

            DatasetSeeder seeder = context.getBean(DatasetSeeder.class);
            assertThrows(IllegalStateException.class,
                    () -> seeder.run(Mockito.mock(ApplicationArguments.class)));
            assertEquals(1, seeder.getExitCode());
        }
    }
}
