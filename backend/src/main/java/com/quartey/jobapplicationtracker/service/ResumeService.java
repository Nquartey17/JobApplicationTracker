package com.quartey.jobapplicationtracker.service;

import com.quartey.jobapplicationtracker.dto.ParsedResumeResponse;
import com.quartey.jobapplicationtracker.dto.ResumeParserResponse;
import com.quartey.jobapplicationtracker.dto.ResumeUploadResponse;
import com.quartey.jobapplicationtracker.entity.ParsedResume;
import com.quartey.jobapplicationtracker.repository.ParsedResumeRepository;
import org.springframework.core.io.Resource;
import com.quartey.jobapplicationtracker.dto.ResumeResponse;
import com.quartey.jobapplicationtracker.entity.Resume;
import com.quartey.jobapplicationtracker.entity.User;
import com.quartey.jobapplicationtracker.repository.ResumeRepository;
import com.quartey.jobapplicationtracker.repository.UserRepository;
import org.jspecify.annotations.NonNull;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Service
public class ResumeService {

    private final ResumeRepository resumeRepository;
    private final UserRepository userRepository;
    private final Path storageDirectory;
    private final ResumeParserService resumeParserService;
    private final ParsedResumeRepository parsedResumeRepository;
    private final ObjectMapper objectMapper;


    public ResumeService(ResumeRepository resumeRepository,
                         UserRepository userRepository,
                         @Value("${app.upload.resume-dir:uploads/resumes}") //Using Spring Value, not lombok
                         String uploadDirectory, ResumeParserService resumeParserService, ParsedResumeRepository parsedResumeRepository, ObjectMapper objectMapper) {
        this.resumeRepository = resumeRepository;
        this.userRepository = userRepository;
        this.storageDirectory = Paths.get(uploadDirectory)
                .toAbsolutePath()
                .normalize();
        this.resumeParserService = resumeParserService;
        this.parsedResumeRepository = parsedResumeRepository;
        this.objectMapper = objectMapper;
    }

    @Transactional
    public ResumeUploadResponse uploadResume(String name, Integer version, MultipartFile file,
                                             JwtAuthenticationToken authentication) {

        String extension = getString(name, version, file);

        System.out.println("Filename: " + file.getOriginalFilename());
        System.out.println("Content Type: " + file.getContentType());
        System.out.println("Extension: " + extension);

        boolean validContentType = isValidContentType(file, extension);

        if (!validContentType) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "File type does not match the allowed formats (PDF or DOCX)");
        }

        String username = authentication.getToken().getSubject();
        ResumeParserResponse parsedData;

        // Handle exception thrown by ResumeParserService. Converts an I/O failure into an HTTP 502 response,
        // Indicating that Spring Boot couldn't successfully communicate with the parser.
        try {
            parsedData = resumeParserService.parseResume(file);
        } catch (IOException e) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY,
                    "Could not communicate with the resume parser", e);
        }

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "User not found"));

        // UUID used for stored filename so two uploads with the same name won't overwrite each other
        // Generate a unique filename (randomly generated identifier and appends extension)
        String storedFileName = UUID.randomUUID() + extension;
        // Constructs the full path where the file should be saved
        // storageDirectory.resolve(storedFileName) combines the directory path with the filename.
        // .normalize() cleans up unnecessary path elements such as . and ..
        Path target = storageDirectory.resolve(storedFileName).normalize();

        // If the target path is outside the designated resume storage directory, reject the operation
        if (!target.startsWith(storageDirectory)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Invalid file path");
        }

        try {
            Files.createDirectories(storageDirectory); // create the resume storage directory if it doesn't already exist
            file.transferTo(target); // save uploaded file
        } catch (IOException e) {
            throw new ResponseStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR, "Could not store resume file");
            // Can fail because disk is full, filesystem unavailable, no permission to write to directory, etc.
        }

        Resume resume = new Resume();
        resume.setUser(user);
        resume.setName(name.trim());
        resume.setVersion(version == null ? 1 : version);
        resume.setFilePath(target.toString());

        Resume savedResume = resumeRepository.save(resume); // Save original resume
        saveParsedResume(savedResume, parsedData); // Save extracted information

        ResumeResponse resumeResponse = new ResumeResponse(
                savedResume.getId(),
                savedResume.getName(),
                savedResume.getVersion(),
                savedResume.getCreatedAt(),
                savedResume.getUpdatedAt()
        );

        return new ResumeUploadResponse(resumeResponse, parsedData);
    }

    private static boolean isValidContentType(MultipartFile file, String extension) {
        if (!extension.equals(".pdf") && !extension.equals(".docx")) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Only PDF and DOCX files are supported");
        }

        String contentType= file.getContentType();

        return (extension.equals(".pdf")
        && "application/pdf".equals(contentType))
                || (extension.equals(".docx")
        && "application/vnd.openxmlformats-officedocument.wordprocessingml.document"
                .equals(contentType));
    }

    private static @NonNull String getString(String name, Integer version, MultipartFile file) {
        if (name == null || name.isBlank() || name.length() > 255) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Resume name can't be empty or over 255 characters");
        }

        if (file == null || file.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "A resume file is required");
        }

        if (file.getSize() > 5L * 1024 * 1024) {
            throw new ResponseStatusException(
                    HttpStatus.CONTENT_TOO_LARGE, "Resume file must not exceed 5 MB");
        }

        return getString(version, file);
    }

    private static @NonNull String getString(Integer version, MultipartFile file) {
        if (version != null && version < 1) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Resume version must be at least 1");
        }

        String originalName = file.getOriginalFilename();
        String extension = "";

        // Find index of the dot and get the text after as the file extension
        if (originalName != null) {
            int dotIndex = originalName.lastIndexOf('.');
            if (dotIndex >= 0) {
                extension = originalName.substring(dotIndex)
                        .toLowerCase(Locale.ROOT);
            }
        }
        return extension;
    }

    public List<ResumeResponse> getResumes(JwtAuthenticationToken authentication) {

        String username = authentication.getToken().getSubject();

        User user = userRepository.findByUsername(username)
                .orElseThrow(() ->
                        new IllegalArgumentException("User not found"));

        List<Resume> resumes = resumeRepository.findByUser_Id(user.getId());

        return resumes.stream()
                .map(resume -> new ResumeResponse(
                        resume.getId(),
                        resume.getName(),
                        resume.getVersion(),
                        resume.getCreatedAt(),
                        resume.getUpdatedAt()
                ))
                .toList();
    }

    // Using Resource to send the file to Postman/browser
    public ResponseEntity<Resource> downloadResume(Long id, JwtAuthenticationToken authentication) {

        String username = authentication.getToken().getSubject();

        User user = userRepository.findByUsername(username)
                .orElseThrow(() ->
                        new IllegalArgumentException("User not found"));

        Resume resume = resumeRepository.findById(id)
                .orElseThrow(() ->
                        new ResponseStatusException(HttpStatus.NOT_FOUND, "Resume not found"));

        if (!resume.getUser().getId().equals(user.getId())) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Resume not found");
        }

        try {
            //Retrieve the actual file
            Path filePath = Paths.get(resume.getFilePath()).normalize(); //Paths.get -> converts stored file into Java Path
            // normalize() -> cleans up path. UrlResource -> allows Spring to read file and send it as a resource
            Resource resource = new UrlResource(filePath.toUri());

            //Check if file is readable before returning
            if (!resource.exists() || !resource.isReadable()) {
                throw new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Resume file not found");
            }

            //return file to user
            return ResponseEntity.ok()
                    .contentType(MediaType.APPLICATION_OCTET_STREAM) //Specifies the type of file being returned.
                    .header(
                            HttpHeaders.CONTENT_DISPOSITION,
                            "attachment; filename=\"" + filePath.getFileName() + "\"")
                    .body(resource) ;
        } catch (IOException e) {
            throw new ResponseStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "Could not download resume");
        }
    }

    public void deleteResume(Long id, JwtAuthenticationToken authentication) {

        String username = authentication.getToken().getSubject();

        User user = userRepository.findByUsername(username)
                .orElseThrow(() ->
                        new IllegalArgumentException("User not found"));

        Resume resume = resumeRepository.findById(id)
                .orElseThrow(() ->
                        new ResponseStatusException(HttpStatus.NOT_FOUND, "Resume not found"));

        if (!resume.getUser().getId().equals(user.getId())) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Resume not found");
        }

        try {
            // delete the physical file
            Path filePath = Paths.get(resume.getFilePath()).toAbsolutePath().normalize();
            if (!filePath.startsWith(storageDirectory)) {
                throw new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Resume not found");
            }

            Files.delete(filePath);
            resumeRepository.delete(resume); // Delete database record

        } catch (IOException e) {
            throw new ResponseStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR, "Could not delete resume file");
        }
    }

    private void saveParsedResume(Resume savedResume, ResumeParserResponse parsedData) {

        ResumeParserResponse.ExtractedData extractedData = parsedData.extracted_data();
        ParsedResume parsedResume = new ParsedResume();
        parsedResume.setResume(savedResume);

        // Converts each extracted section into JSON that Hibernate can persist in JSONB columns
        parsedResume.setSkills(objectMapper.valueToTree(extractedData.skills()));
        parsedResume.setEducation(objectMapper.valueToTree(extractedData.education()));
        parsedResume.setWorkExperience(objectMapper.valueToTree(extractedData.work_experience()));

        parsedResumeRepository.save(parsedResume);
    }


    public ParsedResumeResponse getParsedResume(Long id, JwtAuthenticationToken authentication) {

        String username = authentication.getToken().getSubject();

        User user = userRepository.findByUsername(username)
                .orElseThrow(() ->
                        new IllegalArgumentException("User not found"));

        Resume resume = resumeRepository.findById(id)
                .orElseThrow(() ->
                        new ResponseStatusException(HttpStatus.NOT_FOUND, "Resume not found"));

        if (!resume.getUser().getId().equals(user.getId())) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Resume not found");
        }

        // Retrieve parsed resume
        ParsedResume parsedResume = parsedResumeRepository.findByResume_Id(id)
                .orElseThrow(() ->
                        new ResponseStatusException(HttpStatus.NOT_FOUND, "Parsed resume data not found"));

        return new ParsedResumeResponse(
                parsedResume.getId(),
                parsedResume.getSkills(),
                parsedResume.getEducation(),
                parsedResume.getWorkExperience(),
                parsedResume.getParsedAt());
    }
}
