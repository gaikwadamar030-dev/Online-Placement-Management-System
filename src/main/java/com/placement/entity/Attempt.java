package com.placement.entity;

import jakarta.persistence.*;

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
    @Version public Long version;
}
