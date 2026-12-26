package com.placement.service;

import static com.placement.service.Input.*;

import com.placement.entity.*;
import com.placement.repository.*;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.stereotype.Service;

import java.nio.file.*;
import java.util.*;

// Business logic for career features.
@Service
public class CareerService {
    private final PortalSupport support;
    private final ResumeRepository resumes;
    private final Path uploadDir;
    private final AiService ai;

    public CareerService(
            PortalSupport support,
            ResumeRepository resumes,
            @Value("${app.upload-dir}") String uploadDirectory,
            AiService ai) {
        this.support = support;
        this.resumes = resumes;
        this.uploadDir = Path.of(uploadDirectory).toAbsolutePath().normalize();
        this.ai = ai;
    }

    public Map<String, Object> ask(Jwt jwt, Map<String, Object> b) throws Exception {
        User u = support.account(jwt, "STUDENT");
        String type = required(b, "type", 40);
        String input = str(b, "input");
        if (!Set.of("resume", "chat", "interview", "match").contains(type))
            throw error(HttpStatus.BAD_REQUEST, "Invalid AI request");
        if (type.equals("resume")) {
            Resume r =
                    resumes.findByStudentId(u.id)
                            .orElseThrow(
                                    () -> error(HttpStatus.BAD_REQUEST, "Upload resume first"));
            if (!Boolean.TRUE.equals(b.get("consent")))
                throw error(
                        HttpStatus.BAD_REQUEST,
                        "Consent required for sending resume text to Gemini");
            try (var doc = Loader.loadPDF(uploadDir.resolve(r.storedName).toFile())) {
                input = new PDFTextStripper().getText(doc);
            }
            if (input.isBlank())
                throw error(HttpStatus.BAD_REQUEST, "PDF contains no extractable text");
        }
        if (input.isBlank())
            throw error(HttpStatus.BAD_REQUEST, "Enter a question or job requirements");
        return ai.run(u.id, type, input);
    }

    public Object history(Jwt jwt) {
        return ai.history(support.account(jwt, "STUDENT").id);
    }
}
