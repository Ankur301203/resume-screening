package com.example.resume_screening.event;

import lombok.*;

import java.time.Instant;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class ResumeUploadedEvent {
    private Long resumeId;
    private String filePath;
    private String fileName;
    private String contentType;
    private long fileSize;
    private Instant occurredAt;
}