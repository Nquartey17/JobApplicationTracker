package com.quartey.jobapplicationtracker.service;

import com.quartey.jobapplicationtracker.dto.SkillMatchResponse;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class ResumeJobMatchingService {

    public SkillMatchResponse compareSkills(List<String> requiredSkills, List<String> resumeSkills) {

        List<String> matchingSkills = new ArrayList<>();
        List<String> missingSkills = new ArrayList<>();

        // Normalize resume skills for case-insensitive comparison
        Set<String> normalizedResumeSkills = new HashSet<>();

        for (String skill : resumeSkills) {
            normalizedResumeSkills.add(skill.trim().toLowerCase(Locale.ROOT));
        }

        // Compare required skills against resume skills
        for (String skill : requiredSkills) {
            if (normalizedResumeSkills.contains(skill.trim().toLowerCase(Locale.ROOT))) {
                matchingSkills.add(skill);
            } else {
                missingSkills.add(skill);
            }
        }

        // Calculate match percentage
        double matchPercentage = requiredSkills.isEmpty() ? 0.0 : (double) matchingSkills.size() / requiredSkills.size() * 100;

        return new SkillMatchResponse(requiredSkills, matchingSkills, missingSkills, matchPercentage);

    }
}
