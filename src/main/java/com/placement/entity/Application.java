package com.placement.entity;

import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(
        name = "applications",
        uniqueConstraints = @UniqueConstraint(columnNames = {"student_id", "job_id"}))
public class Application {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @Column(name = "student_id", nullable = false)
    public Long studentId;

    @Column(name = "job_id", nullable = false)
    public Long jobId;

    public String status = "Applied", interview = "";
    public Instant appliedAt = Instant.now();
}
