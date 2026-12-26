package com.placement.entity;

import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(name = "jobs")
public class Job {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @Column(nullable = false)
    public Long companyId;

    public String company, title, location, skills, salary, type = "Full Time";

    @Column(length = 6000)
    public String description;

    public double minCgpa;
    public boolean open = true;
    public Instant createdAt = Instant.now();
}
