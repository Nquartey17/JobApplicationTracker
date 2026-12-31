package com.quartey.jobapplicationtracker.service;

import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

@Component
public class JobSkillExtractor {

    // Using LinkedHashMap so skills appear in predictable order (Matching order of skill dictionary)
    private static final Map<String, List<String>> SKILL_ALIASES = new LinkedHashMap<>();

    // IMPORTANT: Needs to match list in skill_extractor.py
    static {
        SKILL_ALIASES.put("Java", List.of("Java"));
        SKILL_ALIASES.put("Python", List.of("Python"));
        SKILL_ALIASES.put("JavaScript", List.of("JavaScript", "JS"));
        SKILL_ALIASES.put("C++", List.of("C++"));
        SKILL_ALIASES.put("PHP", List.of("PHP"));
        SKILL_ALIASES.put("SQL", List.of("SQL"));
        SKILL_ALIASES.put("Spring Boot", List.of("Spring Boot", "SpringBoot"));
        SKILL_ALIASES.put("React", List.of("React", "React.js"));
        SKILL_ALIASES.put("Flask", List.of("Flask"));
        SKILL_ALIASES.put("Node.js", List.of("Node.js", "NodeJS"));
        SKILL_ALIASES.put("FastAPI", List.of("FastAPI"));
        SKILL_ALIASES.put("PostgreSQL", List.of("PostgreSQL", "Postgres"));
        SKILL_ALIASES.put("MySQL", List.of("MySQL"));
        SKILL_ALIASES.put("MongoDB", List.of("MongoDB"));
        SKILL_ALIASES.put("AWS", List.of("AWS", "Amazon Web Services"));
        SKILL_ALIASES.put("Microsoft Azure", List.of("Microsoft Azure", "Azure"));
        SKILL_ALIASES.put("Docker", List.of("Docker"));
        SKILL_ALIASES.put("Terraform", List.of("Terraform"));
        SKILL_ALIASES.put("C#", List.of("C#"));
        SKILL_ALIASES.put("Go", List.of("Go"));
        SKILL_ALIASES.put("Ruby", List.of("Ruby"));
        SKILL_ALIASES.put("TypeScript", List.of("TypeScript", "ts"));
        SKILL_ALIASES.put("Angular", List.of("Angular"));
        SKILL_ALIASES.put("Vue.js", List.of("Vue", "Vue.js"));
        SKILL_ALIASES.put("Django", List.of("Django"));
        SKILL_ALIASES.put("GCP", List.of("GCP", "Google Cloud Platform"));
        SKILL_ALIASES.put("JUnit", List.of("JUnit"));
        SKILL_ALIASES.put("Git", List.of("Git"));
        SKILL_ALIASES.put("GitHub", List.of("GitHub"));
        SKILL_ALIASES.put("Selenium", List.of("Selenium"));
        SKILL_ALIASES.put("Kubernetes", List.of("Kubernetes"));
    }

    public List<String> extractSkills(String text) {

        List<String> matches = new ArrayList<>();

        if (text == null || text.isBlank()) {
            return matches;
        }

        for (Map.Entry<String, List<String>> entry : SKILL_ALIASES.entrySet()) {

            for (String alias : entry.getValue()) {
                String pattern = "(?<!\\w)" + Pattern.quote(alias) + "(?!\\w)";

                if (Pattern.compile(pattern, Pattern.CASE_INSENSITIVE).matcher(text).find()) {
                    matches.add(entry.getKey());
                    break;
                }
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
