package com.placement.controller;

import com.placement.entity.*;
import com.placement.service.JobService;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api")
public class JobController {
    private final JobService service;

    public JobController(JobService service) {
        this.service = service;
    }

    @PostMapping("/jobs")
    Job post(@AuthenticationPrincipal Jwt jwt, @RequestBody Map<String, Object> b) {
        return service.post(jwt, b);
    }

    @PutMapping("/jobs/{id}")
    Job edit(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable Long id,
            @RequestBody Map<String, Object> b) {
        return service.edit(jwt, id, b);
    }

    @PostMapping("/jobs/{id}/apply")
    Application apply(@AuthenticationPrincipal Jwt jwt, @PathVariable Long id) {
        return service.apply(jwt, id);
    }

    @PatchMapping("/applications/{id}")
    Application status(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable Long id,
            @RequestBody Map<String, Object> b) {
        return service.status(jwt, id, b);
    }
}
