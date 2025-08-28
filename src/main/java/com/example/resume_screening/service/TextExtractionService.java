package com.example.resume_screening.service;

import lombok.extern.slf4j.Slf4j;
import org.apache.tika.exception.TikaException;
import org.apache.tika.metadata.Metadata;
import org.apache.tika.parser.AutoDetectParser;
import org.apache.tika.parser.ParseContext;
import org.apache.tika.sax.BodyContentHandler;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.xml.sax.SAXException;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;

@Service
@Slf4j
public class TextExtractionService {

    public String extractText(MultipartFile file) {
        try (InputStream inputStream = file.getInputStream()) {
            return parseWithTika(inputStream);
        }
        catch (IOException | TikaException | SAXException e) {
            log.error("Error extracting text from file: {}", file.getOriginalFilename(), e);
            throw new RuntimeException("Failed to extract text from resume", e);
        }
    }

    public String extractText(Path filePath) {
        try (InputStream inputStream = Files.newInputStream(filePath)) {
            return parseWithTika(inputStream);
        }
        catch (IOException | TikaException | SAXException e) {
            log.error("Error extracting text from path: {}", filePath, e);
            throw new RuntimeException("Failed to extract text from resume", e);
        }
    }

    private String parseWithTika(InputStream inputStream) throws IOException, TikaException, SAXException {
        BodyContentHandler handler = new BodyContentHandler(-1); // no char limit
        Metadata metadata = new Metadata();
        AutoDetectParser parser = new AutoDetectParser();
        ParseContext context = new ParseContext();

        parser.parse(inputStream, handler, metadata, context);

        return handler.toString();
    }
}
