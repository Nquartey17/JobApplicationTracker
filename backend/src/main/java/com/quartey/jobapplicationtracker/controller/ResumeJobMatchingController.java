
package com.quartey.jobapplicationtracker.controller;

import com.quartey.jobapplicationtracker.dto.SkillMatchResponse;
import com.quartey.jobapplicationtracker.service.ResumeJobMatchingFacade;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/matches")
public class ResumeJobMatchingController {

    private final ResumeJobMatchingFacade matchingFacade;

    public ResumeJobMatchingController(
            ResumeJobMatchingFacade matchingFacade) {
        this.matchingFacade = matchingFacade;
    }

    @GetMapping("/resumes/{resumeId}/jobs/{jobId}")
    public SkillMatchResponse matchResumeToJob(
            @PathVariable Long resumeId,
            @PathVariable Long jobId,
            Authentication authentication) {

        return matchingFacade.matchResumeToJob(resumeId, jobId, authentication);}
}
