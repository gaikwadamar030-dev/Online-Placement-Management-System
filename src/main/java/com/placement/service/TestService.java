package com.placement.service;

import static com.placement.service.Input.*;
import com.placement.entity.*;
import com.placement.repository.*;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.http.*;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.*;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class TestService {
    private final PortalSupport support;
    private final QuizRepository quizzes;
    private final QuestionRepository questions;
    private final AttemptRepository attempts;
    private final ObjectMapper mapper;

    public TestService(PortalSupport support, QuizRepository quizzes,
            QuestionRepository questions, AttemptRepository attempts, ObjectMapper mapper) {
        this.support = support;
        this.quizzes = quizzes;
        this.questions = questions;
        this.attempts = attempts;
        this.mapper = mapper;
    }

    public Attempt start(Jwt jwt, Long id) {
        User u = support.account(jwt, "STUDENT");
        Quiz q = quizzes.findById(id)
                .orElseThrow(() -> error(HttpStatus.NOT_FOUND, "Test not found"));
        List<Question> selected = selectQuestions(questions.findByQuizIdOrderById(id));
        if (selected.isEmpty()) throw error(HttpStatus.BAD_REQUEST, "No questions available");
        Attempt a = new Attempt();
        a.studentId = u.id;
        a.quizId = id;
        a.deadline = Instant.now().plusSeconds(q.minutes * 60L);
        a.total = selected.size();
        a.questionIds = selected.stream().map(x -> x.id.toString()).collect(Collectors.joining(","));
        return attempts.save(a);
    }

    // The seeded questions are in basic, intermediate, advanced order.
    static List<Question> selectQuestions(List<Question> bank) {
        if (bank.size() <= 20) return new ArrayList<>(bank);
        int first = bank.size() / 3;
        int second = 2 * bank.size() / 3;
        List<Question> selected = new ArrayList<>();
        sample(selected, bank.subList(0, first), 6);
        sample(selected, bank.subList(first, second), 7);
        sample(selected, bank.subList(second, bank.size()), 7);
        return selected;
    }

    private static void sample(List<Question> out, List<Question> group, int count) {
        List<Question> shuffled = new ArrayList<>(group);
        Collections.shuffle(shuffled);
        out.addAll(shuffled.subList(0, Math.min(count, shuffled.size())));
    }

    private Attempt owned(Jwt jwt, Long id) {
        User u = support.account(jwt, "STUDENT");
        Attempt a = attempts.findById(id)
                .orElseThrow(() -> error(HttpStatus.NOT_FOUND, "Attempt not found"));
        if (!a.studentId.equals(u.id)) throw error(HttpStatus.FORBIDDEN, "Attempt unavailable");
        return a;
    }

    private List<Question> assigned(Attempt a) {
        List<Question> bank = questions.findByQuizIdOrderById(a.quizId);
        // Attempts created before this update contained the first five questions.
        if (a.questionIds == null) return bank.stream().limit(a.total).toList();
        Map<Long, Question> byId = bank.stream().collect(Collectors.toMap(q -> q.id, q -> q));
        List<Question> selected = new ArrayList<>();
        for (String id : a.questionIds.split(",")) {
            Question question = byId.get(Long.valueOf(id));
            if (question == null) throw error(HttpStatus.CONFLICT, "Question unavailable; start a new test");
            selected.add(question);
        }
        return selected;
    }

    public List<Question> exam(Jwt jwt, Long id) {
        Attempt a = owned(jwt, id);
        if (a.completedAt != null) throw error(HttpStatus.FORBIDDEN, "Attempt unavailable");
        return assigned(a);
    }

    @Transactional
    public Attempt submit(Jwt jwt, Long id, Map<String, Object> b) {
        Attempt a = owned(jwt, id);
        // A repeat submission returns the saved result without changing marks.
        if (a.completedAt != null) return readReview(a);
        boolean onTime = !Instant.now().isAfter(a.deadline.plusSeconds(5));
        List<Map<String, Object>> review = new ArrayList<>();
        int score = 0;
        for (Question q : assigned(a)) {
            List<String> options = List.of(q.optionA, q.optionB, q.optionC, q.optionD);
            String answer = onTime ? str(b, q.id.toString()) : "";
            int selected = answer.matches("[0-3]") ? Integer.parseInt(answer) : -1;
            boolean correct = selected == q.correct;
            if (correct) score++;
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("prompt", q.prompt);
            row.put("selectedAnswer", selected < 0 ? null : options.get(selected));
            row.put("correctAnswer", options.get(q.correct));
            row.put("status", selected < 0 ? "UNANSWERED" : correct ? "CORRECT" : "INCORRECT");
            row.put("explanation", q.explanation == null ? "" : q.explanation);
            review.add(row);
        }
        a.score = score;
        a.completedAt = Instant.now();
        a.review = review;
        try {
            a.reviewJson = mapper.writeValueAsString(review);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Could not save review", e);
        }
        return attempts.save(a);
    }

    public Attempt review(Jwt jwt, Long id) {
        Attempt a = owned(jwt, id);
        if (a.completedAt == null) throw error(HttpStatus.FORBIDDEN, "Submit the test first");
        return readReview(a);
    }

    private Attempt readReview(Attempt a) {
        if (a.reviewJson == null) return a;
        try {
            a.review = mapper.readValue(a.reviewJson, new TypeReference<List<Map<String, Object>>>() {});
            return a;
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Could not load review", e);
        }
    }
}
