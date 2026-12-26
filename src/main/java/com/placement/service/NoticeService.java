package com.placement.service;

import com.placement.entity.*;
import com.placement.repository.*;

import org.springframework.security.oauth2.jwt.*;
import org.springframework.stereotype.Service;

import java.util.*;

// Business logic for notice features.
@Service
public class NoticeService {
    private final PortalSupport support;
    private final NoticeRepository notices;

    public NoticeService(PortalSupport support, NoticeRepository notices) {
        this.support = support;
        this.notices = notices;
    }

    public Map<String, Object> read(Jwt jwt) {
        User u = support.account(jwt);
        List<Notice> n = notices.findByUserIdOrderByCreatedAtDesc(u.id);
        n.forEach(x -> x.readFlag = true);
        notices.saveAll(n);
        return Map.of("message", "Read");
    }
}
