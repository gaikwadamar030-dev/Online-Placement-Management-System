package com.placement.service;

import static com.placement.service.Input.*;

import com.placement.entity.*;
import com.placement.repository.*;

import org.springframework.http.*;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.*;
import java.util.*;

// Business logic for test features.
@Service
public class TestService {
    private final PortalSupport support;
    private final QuizRepository quizzes;
    private final QuestionRepository questions;
    private final AttemptRepository attempts;

    public TestService(
            PortalSupport support,
            QuizRepository quizzes,
            QuestionRepository questions,
            AttemptRepository attempts) {
        this.support = support;
        this.quizzes = quizzes;
        this.questions = questions;
        this.attempts = attempts;
    }

    public Attempt start(Jwt jwt, Long id) {
        User u = support.account(jwt, "STUDENT");
        Quiz q =
                quizzes.findById(id)
                        .orElseThrow(() -> error(HttpStatus.NOT_FOUND, "Test not found"));
        Attempt a = new Attempt();
        a.studentId = u.id;
        a.quizId = id;
        a.deadline = Instant.now().plusSeconds(q.minutes * 60L);
        a.total = questions.findByQuizIdOrderById(id).size();
        return attempts.save(a);
    }

    public List<Question> exam(Jwt jwt, Long id) {
        User u = support.account(jwt, "STUDENT");
        Attempt a =
                attempts.findById(id)
                        .orElseThrow(() -> error(HttpStatus.NOT_FOUND, "Attempt not found"));
        if (!a.studentId.equals(u.id) || a.completedAt != null)
            throw error(HttpStatus.FORBIDDEN, "Attempt unavailable");
        return questions.findByQuizIdOrderById(a.quizId);
    }

    @Transactional
    public Attempt submit(Jwt jwt, Long id, Map<String, Object> b) {
        User u = support.account(jwt, "STUDENT");
        Attempt a =
                attempts.findById(id)
                        .orElseThrow(() -> error(HttpStatus.NOT_FOUND, "Attempt not found"));
        if (!a.studentId.equals(u.id) || a.completedAt != null)
            throw error(HttpStatus.FORBIDDEN, "Attempt unavailable");
        int score = 0;
        if (!Instant.now().isAfter(a.deadline.plusSeconds(5)))
            for (Question q : questions.findByQuizIdOrderById(a.quizId))
                if (String.valueOf(q.correct).equals(str(b, q.id.toString()))) score++;
        a.score = score;
        a.completedAt = Instant.now();
        return attempts.save(a);
    }
}
