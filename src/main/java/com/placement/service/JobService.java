package com.placement.service;

import static com.placement.service.Input.*;

import com.placement.entity.*;
import com.placement.repository.*;

import org.springframework.http.*;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

// Business logic for job features.
@Service
public class JobService {
    private final PortalSupport support;
    private final JobRepository jobs;
    private final ApplicationRepository apps;
    private final ResumeRepository resumes;

    public JobService(
            PortalSupport support,
            JobRepository jobs,
            ApplicationRepository apps,
            ResumeRepository resumes) {
        this.support = support;
        this.jobs = jobs;
        this.apps = apps;
        this.resumes = resumes;
    }

    @Transactional
    public Job post(Jwt jwt, Map<String, Object> b) {
        User u = support.account(jwt, "COMPANY");
        Job j = new Job();
        j.companyId = u.id;
        j.company = u.name;
        return saveJob(j, b);
    }

    @Transactional
    public Job edit(Jwt jwt, Long id, Map<String, Object> b) {
        User u = support.account(jwt, "COMPANY", "ADMIN");
        Job j = support.job(id);
        if (!u.role.equals("ADMIN") && !j.companyId.equals(u.id))
            throw error(HttpStatus.FORBIDDEN, "Not your job");
        return saveJob(j, b);
    }

    public Job saveJob(Job j, Map<String, Object> b) {
        j.title = required(b, "title", 180);
        j.location = required(b, "location", 120);
        j.skills = required(b, "skills", 250);
        j.salary = required(b, "salary", 100);
        j.type = required(b, "type", 40);
        j.description = required(b, "description", 6000);
        j.minCgpa = number(b, "minCgpa", 0, 10);
        j.open = !Boolean.FALSE.equals(b.get("open"));
        return jobs.save(j);
    }

    @Transactional
    public Application apply(Jwt jwt, Long id) {
        User u = support.account(jwt, "STUDENT");
        Job j = support.job(id);
        if (!j.open || u.cgpa < j.minCgpa)
            throw error(HttpStatus.BAD_REQUEST, "Job closed or minimum CGPA not met");
        if (resumes.findByStudentId(u.id).isEmpty())
            throw error(HttpStatus.BAD_REQUEST, "Upload a resume first");
        if (apps.existsByStudentIdAndJobId(u.id, id))
            throw error(HttpStatus.CONFLICT, "Already applied");
        Application a = new Application();
        a.jobId = id;
        a.studentId = u.id;
        apps.save(a);
        support.notifyUser(j.companyId, "New application for " + j.title);
        return a;
    }

    @Transactional
    public Application status(Jwt jwt, Long id, Map<String, Object> b) {
        User u = support.account(jwt, "COMPANY", "ADMIN");
        Application a =
                apps.findById(id)
                        .orElseThrow(() -> error(HttpStatus.NOT_FOUND, "Application not found"));
        Job j = support.job(a.jobId);
        if (!u.role.equals("ADMIN") && !j.companyId.equals(u.id))
            throw error(HttpStatus.FORBIDDEN, "Not your application");
        String status = required(b, "status", 30);
        if (!Set.of("Applied", "Under Review", "Shortlisted", "Interview", "Selected", "Rejected")
                .contains(status)) throw error(HttpStatus.BAD_REQUEST, "Invalid status");
        a.status = status;
        a.interview = str(b, "interview");
        if (status.equals("Interview") && a.interview.isBlank())
            throw error(HttpStatus.BAD_REQUEST, "Provide interview date/time");
        support.notifyUser(
                a.studentId,
                j.title + ": " + status + (a.interview.isBlank() ? "" : " — " + a.interview));
        return apps.save(a);
    }
}
