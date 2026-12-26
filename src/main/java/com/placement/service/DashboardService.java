package com.placement.service;

import static com.placement.service.Input.*;

import com.placement.entity.*;
import com.placement.repository.*;

import org.springframework.security.oauth2.jwt.*;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

// Business logic for dashboard features.
@Service
public class DashboardService {
    private final PortalSupport support;
    private final UserRepository users;
    private final JobRepository jobs;
    private final ApplicationRepository apps;
    private final NoticeRepository notices;
    private final ResumeRepository resumes;
    private final QuizRepository quizzes;
    private final AttemptRepository attempts;

    public DashboardService(
            PortalSupport support,
            UserRepository users,
            JobRepository jobs,
            ApplicationRepository apps,
            NoticeRepository notices,
            ResumeRepository resumes,
            QuizRepository quizzes,
            AttemptRepository attempts) {
        this.support = support;
        this.users = users;
        this.jobs = jobs;
        this.apps = apps;
        this.notices = notices;
        this.resumes = resumes;
        this.quizzes = quizzes;
        this.attempts = attempts;
    }

    public Map<String, Object> health() {
        return Map.of("status", "ok", "backend", "Spring Boot");
    }

    public Map<String, Object> data(Jwt jwt) {
        User u = support.account(jwt);
        List<Job> js = jobs.findAll();
        List<Application> all = apps.findAll();
        List<User> us = users.findAll();
        List<Job> visible =
                u.role.equals("ADMIN")
                        ? js
                        : u.role.equals("COMPANY")
                                ? js.stream().filter(j -> j.companyId.equals(u.id)).toList()
                                : js.stream().filter(j -> j.open).toList();
        Set<Long> ids = visible.stream().map(j -> j.id).collect(Collectors.toSet());
        List<Application> as =
                all.stream()
                        .filter(
                                a ->
                                        u.role.equals("ADMIN")
                                                || u.role.equals("STUDENT")
                                                        && a.studentId.equals(u.id)
                                                || u.role.equals("COMPANY")
                                                        && ids.contains(a.jobId))
                        .toList();
        List<Map<String, Object>> rows =
                as.stream()
                        .map(
                                a -> {
                                    Map<String, Object> row = new LinkedHashMap<>();
                                    row.put("id", a.id);
                                    row.put("jobId", a.jobId);
                                    row.put("studentId", a.studentId);
                                    row.put("status", a.status);
                                    row.put("interview", a.interview);
                                    row.put("appliedAt", a.appliedAt);
                                    Job j =
                                            js.stream()
                                                    .filter(x -> x.id.equals(a.jobId))
                                                    .findFirst()
                                                    .orElse(null);
                                    row.put("title", j == null ? "Closed job" : j.title);
                                    row.put("company", j == null ? "" : j.company);
                                    User s =
                                            us.stream()
                                                    .filter(x -> x.id.equals(a.studentId))
                                                    .findFirst()
                                                    .orElse(null);
                                    row.put("student", s == null ? "Unknown" : s.name);
                                    row.put("cgpa", s == null ? 0 : s.cgpa);
                                    return row;
                                })
                        .toList();
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("user", u);
        out.put("jobs", visible);
        out.put("applications", rows);
        out.put("users", u.role.equals("ADMIN") ? us : List.of());
        out.put("notices", notices.findByUserIdOrderByCreatedAtDesc(u.id));
        out.put(
                "resume",
                u.role.equals("STUDENT") ? resumes.findByStudentId(u.id).orElse(null) : null);
        out.put("tests", quizzes.findAll());
        out.put("attempts", u.role.equals("STUDENT") ? attempts.findByStudentId(u.id) : List.of());
        return out;
    }

    public User profile(Jwt jwt, Map<String, Object> b) {
        User u = support.account(jwt);
        u.name = required(b, "name", 150);
        u.phone = str(b, "phone");
        u.college = str(b, "college");
        u.branch = str(b, "branch");
        u.skills = str(b, "skills");
        if (u.role.equals("STUDENT")) {
            u.cgpa = number(b, "cgpa", 0, 10);
            u.graduationYear = (int) number(b, "graduationYear", 2000, 2100);
        }
        return users.save(u);
    }
}
