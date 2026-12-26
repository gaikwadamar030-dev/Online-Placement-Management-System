package com.placement.controller;

import com.placement.entity.*;
import com.placement.service.DashboardService;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api")
public class DashboardController {
    private final DashboardService service;

    public DashboardController(DashboardService service) {
        this.service = service;
    }

    @GetMapping("/health")
    Map<String, Object> health() {
        return service.health();
    }

    @GetMapping("/data")
    Map<String, Object> data(@AuthenticationPrincipal Jwt jwt) {
        return service.data(jwt);
    }

    @PutMapping("/profile")
    User profile(@AuthenticationPrincipal Jwt jwt, @RequestBody Map<String, Object> b) {
        return service.profile(jwt, b);
    }
}
