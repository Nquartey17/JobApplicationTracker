
package com.quartey.jobapplicationtracker.service;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class JobSkillExtractorTest {

    private final JobSkillExtractor jobSkillExtractor =
            new JobSkillExtractor();

    @Test
    void shouldRecognizeSkillAliases() {

        String description = """
                Looking for a developer with JS, Postgres,
                Amazon Web Services, and NodeJS experience.
                """;

        List<String> result =
                jobSkillExtractor.extractSkills(description);

        assertEquals(
                List.of("JavaScript", "Node.js", "PostgreSQL", "AWS"),
                result
        );
    }


    @Test
    void shouldNotReturnDuplicateSkillsWhenAliasesArePresent() {

        String description = """
            Looking for a developer experienced in JavaScript,
            JS, PostgreSQL, and Postgres.
            """;

        List<String> result =
                jobSkillExtractor.extractSkills(description);

        assertEquals(
                List.of("JavaScript", "PostgreSQL"),
                result
        );
    }

}
