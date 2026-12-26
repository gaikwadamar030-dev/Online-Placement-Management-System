package com.placement.service;

import static com.placement.service.Input.*;

import com.placement.entity.*;
import com.placement.repository.*;

import org.springframework.http.*;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class PortalSupport {
    private final UserRepository users;
    private final JobRepository jobs;
    private final NoticeRepository notices;

    public PortalSupport(UserRepository users, JobRepository jobs, NoticeRepository notices) {
        this.users = users;
        this.jobs = jobs;
        this.notices = notices;
    }

    public User account(Jwt jwt, String... roles) {
        if (jwt == null) throw error(HttpStatus.UNAUTHORIZED, "Sign in first");
        User u =
                users.findById(Long.valueOf(jwt.getSubject()))
                        .orElseThrow(() -> error(HttpStatus.UNAUTHORIZED, "Account unavailable"));
        if (!u.active || !u.approved)
            throw error(HttpStatus.FORBIDDEN, "Account inactive or awaiting approval");
        if (roles.length > 0 && !Arrays.asList(roles).contains(u.role))
            throw error(HttpStatus.FORBIDDEN, "Role not authorized");
        return u;
    }

    public Job job(Long id) {
        return jobs.findById(id).orElseThrow(() -> error(HttpStatus.NOT_FOUND, "Job not found"));
    }

    public void notifyUser(Long id, String msg) {
        Notice n = new Notice();
        n.userId = id;
        n.message = msg;
        notices.save(n);
    }
}
