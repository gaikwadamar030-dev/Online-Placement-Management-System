package com.placement.controller;

import com.placement.service.CareerService;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api")
public class CareerController {
    private final CareerService service;

    public CareerController(CareerService service) {
        this.service = service;
    }

    @PostMapping("/ai")
    Map<String, Object> ask(@AuthenticationPrincipal Jwt jwt, @RequestBody Map<String, Object> b)
            throws Exception {
        return service.ask(jwt, b);
    }

    @GetMapping("/ai/history")
    Object history(@AuthenticationPrincipal Jwt jwt) {
        return service.history(jwt);
    }
}
