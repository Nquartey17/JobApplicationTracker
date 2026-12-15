package com.quartey.jobapplicationtracker.service;

import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

@Component
public class JobSkillExtractor {
    // IMPORTANT: Needs to match list in skill_extractor.py
    private static final List<String> SKILLS = List.of("Java", "Python", "JavaScript", "C++", "PHP", "SQL",
            "Spring Boot", "React", "Flask", "Node.js", "FastAPI", "PostgreSQL", "MySQL", "MongoDB", "AWS",
            "Microsoft Azure", "Docker", "Terraform");

    public List<String> extractSkills(String text) {

        List<String> matches = new ArrayList<>();

        if (text == null || text.isBlank()) {
            return matches;
        }

        for (String skill : SKILLS) {
            // Avoid special characters in skill names
            String pattern = "(?<!\\w)" + Pattern.quote(skill) + "(?!\\w)";

            // Search without considering capitalization
            if (Pattern.compile(pattern, Pattern.CASE_INSENSITIVE).matcher(text).find()) {
                matches.add(skill);
            }
        }
        return matches;
    }

    //Testing code
    public static void main(String[] args) {

        JobSkillExtractor extractor = new JobSkillExtractor();

        String description = """
            We need a developer experienced in Java,
            Spring Boot, PostgreSQL, AWS, and Docker.
            """;

        System.out.println(extractor.extractSkills(description));
    }
}
