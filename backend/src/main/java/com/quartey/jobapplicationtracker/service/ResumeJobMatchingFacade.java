package com.quartey.jobapplicationtracker.service;

import com.quartey.jobapplicationtracker.dto.SkillMatchResponse;
import com.quartey.jobapplicationtracker.entity.Job;
import com.quartey.jobapplicationtracker.entity.ParsedResume;
import com.quartey.jobapplicationtracker.entity.Resume;
import com.quartey.jobapplicationtracker.entity.User;
import com.quartey.jobapplicationtracker.repository.JobRepository;
import com.quartey.jobapplicationtracker.repository.ParsedResumeRepository;
import com.quartey.jobapplicationtracker.repository.ResumeRepository;
import com.quartey.jobapplicationtracker.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import tools.jackson.databind.JsonNode;

import java.util.ArrayList;
import java.util.List;

// Database integration service - retrieves database records and coordinates the matching process
@Service
public class ResumeJobMatchingFacade {

    private final JobRepository jobRepository;
    private final ResumeRepository resumeRepository;
    private final ParsedResumeRepository parsedResumeRepository;
    private final UserRepository userRepository;
    private final JobSkillExtractor jobSkillExtractor;
    private final ResumeJobMatchingService matchingService;

    public ResumeJobMatchingFacade(JobRepository jobRepository, ResumeRepository resumeRepository,
            ParsedResumeRepository parsedResumeRepository, UserRepository userRepository,
            JobSkillExtractor jobSkillExtractor, ResumeJobMatchingService matchingService) {

        this.jobRepository = jobRepository;
        this.resumeRepository = resumeRepository;
        this.parsedResumeRepository = parsedResumeRepository;
        this.userRepository = userRepository;
        this.jobSkillExtractor = jobSkillExtractor;
        this.matchingService = matchingService;
    }

    public SkillMatchResponse matchResumeToJob(Long resumeId, Long jobId, Authentication authentication) {

        String username = authentication.getName();

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "User not found"));

        // Retrieve the job
        Job job = jobRepository.findById(jobId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Job not found"));

        // Verify job ownership
        if (!job.getUser().getId().equals(user.getId())) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Job not found");
        }

        // Retrieve the resume
        Resume resume = resumeRepository.findById(resumeId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Resume not found"));

        // Verify resume ownership
        if (!resume.getUser().getId().equals(user.getId())) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Resume not found");
        }

        // Retrieve parsed resume information
        ParsedResume parsedResume =
                parsedResumeRepository.findByResume_Id(resumeId)
                        .orElseThrow(() -> new ResponseStatusException(
                                HttpStatus.NOT_FOUND, "Parsed resume data not found"));

        // Extract required skills from the job description
        List<String> requiredSkills = jobSkillExtractor.extractSkills(job.getDescription());

        // Convert JSONB skills into a Java List
        List<String> resumeSkills = extractResumeSkills(parsedResume.getSkills());

        // Compare skills
        return matchingService.compareSkills(requiredSkills, resumeSkills);
    }

    private List<String> extractResumeSkills(JsonNode skillsNode) {

        List<String> skills = new ArrayList<>();

        if (skillsNode == null || !skillsNode.isArray()) {
            return skills;
        }

        for (JsonNode skill : skillsNode) {
            if (skill.isTextual()) {
                skills.add(skill.asString());
            }
        }

        return skills;
    }
}
