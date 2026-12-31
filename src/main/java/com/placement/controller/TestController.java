package com.placement.controller;

import com.placement.entity.*;
import com.placement.service.TestService;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api")
public class TestController {
    private final TestService service;

    public TestController(TestService service) {
        this.service = service;
    }

    @PostMapping("/tests/{id}/start")
    Attempt start(@AuthenticationPrincipal Jwt jwt, @PathVariable Long id) {
        return service.start(jwt, id);
    }

    @GetMapping("/tests/attempts/{id}/questions")
    List<Question> exam(@AuthenticationPrincipal Jwt jwt, @PathVariable Long id) {
        return service.exam(jwt, id);
    }

    @GetMapping("/tests/attempts/{id}/review")
    Attempt review(@AuthenticationPrincipal Jwt jwt, @PathVariable Long id) {
        return service.review(jwt, id);
    }

    @PostMapping("/tests/attempts/{id}/submit")
    Attempt submit(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable Long id,
            @RequestBody Map<String, Object> b) {
        return service.submit(jwt, id, b);
    }
}
