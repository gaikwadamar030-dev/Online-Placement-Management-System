package com.placement.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(name = "resumes")
public class Resume {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @Column(nullable = false, unique = true)
    public Long studentId;

    public String fileName;
    @JsonIgnore public String storedName;
    public long size;
    public Instant uploadedAt = Instant.now();
}
