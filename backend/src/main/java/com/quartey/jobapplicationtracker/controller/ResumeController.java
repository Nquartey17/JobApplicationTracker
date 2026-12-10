package com.quartey.jobapplicationtracker.controller;

import com.quartey.jobapplicationtracker.dto.ParsedResumeResponse;
import com.quartey.jobapplicationtracker.dto.ResumeResponse;
import com.quartey.jobapplicationtracker.dto.ResumeUploadResponse;
import com.quartey.jobapplicationtracker.service.ResumeService;
import jakarta.validation.constraints.NotBlank;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/resumes")
@Validated // enable validation of the parameters passed into your controller methods
public class ResumeController {

    public final ResumeService resumeService;

    public ResumeController(ResumeService resumeService) {
        this.resumeService = resumeService;
    }

    @PostMapping(consumes = "multipart/form-data")
    @ResponseStatus(HttpStatus.CREATED) // File successfully created
    public ResumeUploadResponse uploadResume(
            @RequestParam("name") @NotBlank
            String name,

            @RequestParam(value = "version", required = false)
            Integer version,

            @RequestParam("file")
            MultipartFile file, // Files of different types (PDF and DOCX in this case)

            JwtAuthenticationToken authentication) {
        return resumeService.uploadResume(name, version, file, authentication);

    }

    @GetMapping
    public ResponseEntity<List<ResumeResponse>> getResumes(JwtAuthenticationToken authentication) {

        List<ResumeResponse> resumes = resumeService.getResumes(authentication);
        return ResponseEntity.ok(resumes);
    }

    @GetMapping("/{id}/file") //Using PathVariable to extract resume ID from the URL
    public ResponseEntity<Resource> downloadResume(@PathVariable Long id, JwtAuthenticationToken authentication) {
        return resumeService.downloadResume(id, authentication);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteResume(@PathVariable Long id,JwtAuthenticationToken authentication) {
        resumeService.deleteResume(id, authentication);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/{id}/parsed")
    public ResponseEntity<ParsedResumeResponse> getParsedResume(@PathVariable Long id, JwtAuthenticationToken authentication) {
        return ResponseEntity.ok(resumeService.getParsedResume(id, authentication));
    }

}
