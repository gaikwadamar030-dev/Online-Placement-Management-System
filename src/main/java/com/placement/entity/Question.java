package com.placement.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.*;

@Entity
@Table(name = "questions")
public class Question {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    public Long quizId;
    public String prompt;
    public String optionA, optionB, optionC, optionD;
    @JsonIgnore @Column(length = 1000) public String explanation;
    @JsonIgnore public int correct;
}
