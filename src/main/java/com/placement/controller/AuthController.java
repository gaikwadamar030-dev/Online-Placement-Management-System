package com.placement.controller;

import com.placement.service.AuthService;

import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api")
public class AuthController {
    private final AuthService service;

    public AuthController(AuthService service) {
        this.service = service;
    }

    @PostMapping("/auth/register")
    Map<String, Object> register(@RequestBody Map<String, Object> b) {
        return service.register(b);
    }

    @PostMapping("/auth/login")
    Map<String, Object> login(@RequestBody Map<String, Object> b) {
        return service.login(b);
    }
}
