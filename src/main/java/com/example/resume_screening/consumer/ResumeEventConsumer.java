package com.example.resume_screening.consumer;

import com.example.resume_screening.event.ResumeUploadedEvent;
import com.example.resume_screening.repository.ResumeRepository;
import com.example.resume_screening.service.TextExtractionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.transaction.annotation.Transactional;

import java.nio.file.Path;

@Component
@Slf4j
@RequiredArgsConstructor
public class ResumeEventConsumer {
    private final TextExtractionService textExtractionService;
    private final ResumeRepository resumeRepository;

    @KafkaListener(topics = "resume.uploaded.v1", groupId = "resume-parser-group")
    @Transactional
    public void onResumeUpload(@Payload ResumeUploadedEvent event, Acknowledgment ack){
        log.info("Consuming ResumeUploadedEvent for id {}", event.getResumeId());
        var resume = resumeRepository.findById(event.getResumeId())
                .orElseThrow(()->new IllegalStateException("Resume not found: "+event.getResumeId()));
        String text = textExtractionService.extractText(Path.of(event.getFilePath()));
        resume.setExtractedText(text);
        resumeRepository.save(resume);

        ack.acknowledge();
        log.info("Parsed & Uploaded resume {}", event.getResumeId());
    }
}
