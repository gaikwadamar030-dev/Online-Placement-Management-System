package com.placement.entity;

import jakarta.persistence.*;
import com.fasterxml.jackson.annotation.JsonIgnore;
import java.util.*;

import java.time.Instant;

@Entity
@Table(name = "test_attempts")
public class Attempt {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    public Long studentId, quizId;
    public Instant startedAt = Instant.now(), deadline, completedAt;
    public int score, total;
    @JsonIgnore @Column(columnDefinition = "TEXT") public String questionIds;
    @JsonIgnore @Column(columnDefinition = "TEXT") public String reviewJson;
    @Transient public List<Map<String, Object>> review;
    @Version public Long version;
}
