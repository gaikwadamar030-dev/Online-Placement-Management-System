package com.placement.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "assessments")
public class Quiz {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    public String title;
    public int minutes = 10;
}
