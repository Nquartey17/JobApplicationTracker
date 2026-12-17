
package com.quartey.jobapplicationtracker.dto;

import java.util.List;

public record SkillMatchResponse(List<String> requiredSkills, List<String> matchingSkills,
        List<String> missingSkills, double matchPercentage) {}
