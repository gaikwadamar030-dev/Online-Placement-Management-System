package com.placement.repository;

import com.placement.entity.*;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.*;

public interface AttemptRepository extends JpaRepository<Attempt, Long> {
    List<Attempt> findByStudentId(Long studentId);
}
