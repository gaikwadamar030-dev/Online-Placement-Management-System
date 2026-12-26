package com.placement.service;

import static com.placement.service.Input.*;

import com.placement.entity.*;
import com.placement.repository.*;

import org.apache.pdfbox.Loader;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.http.*;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.nio.file.*;
import java.time.*;
import java.util.*;

// Business logic for resume features.
@Service
public class ResumeService {
    private final PortalSupport support;
    private final ApplicationRepository apps;
    private final ResumeRepository resumes;
    private final Path uploadDir;

    public ResumeService(
            PortalSupport support,
            ApplicationRepository apps,
            ResumeRepository resumes,
            @Value("${app.upload-dir}") String uploadDirectory) {
        this.support = support;
        this.apps = apps;
        this.resumes = resumes;
        this.uploadDir = Path.of(uploadDirectory).toAbsolutePath().normalize();
    }

    @Transactional
    public Resume upload(Jwt jwt, MultipartFile file) throws Exception {
        User u = support.account(jwt, "STUDENT");
        if (file.isEmpty()
                || file.getSize() > 5 * 1024 * 1024
                || !"application/pdf".equals(file.getContentType()))
            throw error(HttpStatus.BAD_REQUEST, "Choose a PDF under 5 MB");
        byte[] bytes = file.getBytes();
        try (var doc = Loader.loadPDF(bytes)) {
            if (doc.getNumberOfPages() > 25)
                throw error(HttpStatus.BAD_REQUEST, "Maximum 25 pages");
        } catch (java.io.IOException e) {
            throw error(HttpStatus.BAD_REQUEST, "Invalid PDF");
        }
        Files.createDirectories(uploadDir);
        Resume r = resumes.findByStudentId(u.id).orElseGet(Resume::new);
        r.studentId = u.id;
        r.fileName =
                Optional.ofNullable(file.getOriginalFilename())
                        .orElse("resume.pdf")
                        .replaceAll("[^a-zA-Z0-9._ -]", "_");
        r.storedName = UUID.randomUUID() + ".pdf";
        r.size = file.getSize();
        r.uploadedAt = Instant.now();
        Files.write(uploadDir.resolve(r.storedName), bytes);
        resumes.save(r);
        // Keep prior immutable file until a cleanup job verifies it is unreferenced.
        return r;
    }

    public ResponseEntity<FileSystemResource> download(Jwt jwt, Long studentId) {
        User u = support.account(jwt);
        boolean allowed =
                u.role.equals("ADMIN")
                        || u.id.equals(studentId)
                        || u.role.equals("COMPANY")
                                && apps.findByStudentId(studentId).stream()
                                        .anyMatch(a -> support.job(a.jobId).companyId.equals(u.id));
        if (!allowed) throw error(HttpStatus.FORBIDDEN, "Resume access denied");
        Resume r =
                resumes.findByStudentId(studentId)
                        .orElseThrow(() -> error(HttpStatus.NOT_FOUND, "Resume unavailable"));
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(
                        "Content-Disposition",
                        ContentDisposition.attachment().filename(r.fileName).build().toString())
                .body(new FileSystemResource(uploadDir.resolve(r.storedName)));
    }

    @Transactional
    public Map<String, Object> removeResume(Jwt jwt) {
        User u = support.account(jwt, "STUDENT");
        resumes.findByStudentId(u.id).ifPresent(resumes::delete);
        return Map.of(
                "message", "Resume removed. Unreferenced files require administrator cleanup.");
    }
}
