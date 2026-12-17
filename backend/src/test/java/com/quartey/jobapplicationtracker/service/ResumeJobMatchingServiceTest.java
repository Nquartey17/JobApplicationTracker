
package com.quartey.jobapplicationtracker.service;

import com.quartey.jobapplicationtracker.dto.SkillMatchResponse;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ResumeJobMatchingServiceTest {

    private final ResumeJobMatchingService matchingService =
            new ResumeJobMatchingService();

    @Test
    void compareSkills_shouldReturnCorrectMatchPercentage() {

        List<String> requiredSkills = List.of(
                "Java", "Python", "Spring Boot",
                "PostgreSQL", "AWS"
        );

        List<String> resumeSkills = List.of(
                "Java", "Python", "Spring Boot",
                "MySQL", "React"
        );

        SkillMatchResponse result =
                matchingService.compareSkills(
                        requiredSkills, resumeSkills
                );

        assertEquals(60.0, result.matchPercentage(), 0.001);

        assertEquals(
                List.of("Java", "Python", "Spring Boot"),
                result.matchingSkills()
        );

        assertEquals(
                List.of("PostgreSQL", "AWS"),
                result.missingSkills()
        );
    }
}
