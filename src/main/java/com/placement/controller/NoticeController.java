package com.placement.controller;

import com.placement.service.NoticeService;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api")
public class NoticeController {
    private final NoticeService service;

    public NoticeController(NoticeService service) {
        this.service = service;
    }

    @PostMapping("/notices/read")
    Map<String, Object> read(@AuthenticationPrincipal Jwt jwt) {
        return service.read(jwt);
    }
}
