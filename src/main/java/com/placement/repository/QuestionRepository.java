package com.placement.repository;

import com.placement.entity.*;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.*;

public interface QuestionRepository extends JpaRepository<Question, Long> {
    List<Question> findByQuizIdOrderById(Long quizId);
}
