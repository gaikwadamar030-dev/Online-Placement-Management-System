package com.placement.controller;

import com.placement.entity.*;
import com.placement.service.ResumeService;

import org.springframework.core.io.FileSystemResource;
import org.springframework.http.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.*;

@RestController
@RequestMapping("/api")
public class ResumeController {
    private final ResumeService service;

    public ResumeController(ResumeService service) {
        this.service = service;
    }

    @PostMapping("/resume")
    Resume upload(@AuthenticationPrincipal Jwt jwt, @RequestParam("file") MultipartFile file)
            throws Exception {
        return service.upload(jwt, file);
    }

    @GetMapping("/resume/{studentId}")
    ResponseEntity<FileSystemResource> download(
            @AuthenticationPrincipal Jwt jwt, @PathVariable Long studentId) {
        return service.download(jwt, studentId);
    }

    @DeleteMapping("/resume")
    Map<String, Object> removeResume(@AuthenticationPrincipal Jwt jwt) {
        return service.removeResume(jwt);
    }
}
