package com.example.resume_screening.dto;

import com.example.resume_screening.entity.Resume;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
@AllArgsConstructor
public class ResumeResponse {
    private Long id;
    private String fileName;
    private String filePath;
    private LocalDateTime uploadedAt;

    public static ResumeResponse fromEntity(Resume resume) {
        return ResumeResponse.builder()
                .id(resume.getId())
                .fileName(resume.getFileName())
                .filePath(resume.getFilePath())
                .uploadedAt(resume.getCreatedAt())
                .build();
    }
}
