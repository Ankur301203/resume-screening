package com.example.resume_screening.service;

import com.example.resume_screening.dto.ResumeResponse;
import com.example.resume_screening.entity.Resume;
import com.example.resume_screening.exception.ResumeStorageException;
import com.example.resume_screening.repository.ResumeRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Slf4j
public class ResumeService {
    private final ResumeRepository resumeRepository;

    private final TextExtractionService textExtractionService;

    @Value("${app.upload-dir:uploads/}")
    private String uploadDir;
    @Transactional
    public ResumeResponse uploadResume(MultipartFile file){
        log.info("Uploading resume: {}", file.getOriginalFilename());

        try{

            // checking if dir exists
            Path dirPath = Paths.get(uploadDir);
            Files.createDirectories(dirPath);

            // saving file locally
            Path filePath = dirPath.resolve(file.getOriginalFilename());
            file.transferTo(filePath.toFile());

            // extracting text
            String extractedText = textExtractionService.extractText(file);

            // saving in db
            Resume resume = new Resume();
            resume.setFileName(file.getOriginalFilename());
            resume.setFilePath(filePath.toString());
            resume.setExtractedText(extractedText);
            resume.setCreatedAt(LocalDateTime.now());
            resume.setUpdatedAt(LocalDateTime.now());

            Resume saved = resumeRepository.save(resume);

            return ResumeResponse.fromEntity(resume);
        }
        catch (IOException e){
            log.error("I/O Error saving resume {}", file.getOriginalFilename(), e);
            throw new ResumeStorageException("Failed to store resume", e);
        }
    }

    @Transactional(readOnly = true)
    public ResumeResponse getResume(Long id) {
        log.debug("Fetching resume with id {}", id);

        Resume resume = resumeRepository.findById(id)
                .orElseThrow(() -> new ResumeStorageException("Resume not found with id: " + id, null));

        return ResumeResponse.fromEntity(resume);
    }

}
