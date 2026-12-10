package com.quartey.jobapplicationtracker.dto;

import tools.jackson.databind.JsonNode;

import java.time.LocalDateTime;

public record ParsedResumeResponse(Long id, JsonNode skills, JsonNode education, JsonNode workExperience,
                                   LocalDateTime parsedAt) {
}
