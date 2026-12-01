package com.quartey.jobapplicationtracker.repository;

import com.quartey.jobapplicationtracker.entity.ParsedResume;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

// JpaRepo gives standard database operations (save(), findById(), delete(), etc)
public interface ParsedResumeRepository extends JpaRepository<ParsedResume, Long> {
    // Get parsed info using original resume ID ("Optional" return for resume that hasn't been parsed)
    Optional<ParsedResume> findByResume_Id(Long resumeId);
}
