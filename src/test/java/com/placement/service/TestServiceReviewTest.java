package com.placement.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.placement.entity.*;
import com.placement.repository.*;
import org.junit.jupiter.api.Test;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.server.ResponseStatusException;
import java.time.Instant;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class TestServiceReviewTest {
    @Test
    void choosesTwentyDistinctQuestionsAcrossDifficultyGroups() {
        List<Question> bank = new ArrayList<>();
        for (long i = 1; i <= 25; i++) {
            Question q = new Question();
            q.id = i;
            bank.add(q);
        }
        List<Question> selected = TestService.selectQuestions(bank);
        assertEquals(20, selected.size());
        assertEquals(20, selected.stream().map(q -> q.id).distinct().count());
        assertEquals(6, selected.stream().filter(q -> q.id <= 8).count());
        assertEquals(7, selected.stream().filter(q -> q.id > 8 && q.id <= 16).count());
        assertEquals(7, selected.stream().filter(q -> q.id > 16).count());
    }

    @Test
    void scoresAndStoresReviewOnlyAfterSubmission() throws Exception {
        PortalSupport support = mock(PortalSupport.class);
        QuizRepository quizzes = mock(QuizRepository.class);
        QuestionRepository questions = mock(QuestionRepository.class);
        AttemptRepository attempts = mock(AttemptRepository.class);
        Jwt jwt = mock(Jwt.class);
        User user = new User();
        user.id = 1L;
        when(support.account(jwt, "STUDENT")).thenReturn(user);
        Attempt a = new Attempt();
        a.id = 10L;
        a.quizId = 2L;
        a.studentId = 1L;
        a.deadline = Instant.now().plusSeconds(60);
        a.questionIds = "11,12,13";
        a.total = 3;
        when(attempts.findById(10L)).thenReturn(Optional.of(a));
        when(attempts.save(a)).thenReturn(a);
        List<Question> bank = new ArrayList<>();
        for (long id = 11; id <= 13; id++) {
            Question q = new Question();
            q.id = id;
            q.prompt = "Question " + id;
            q.optionA = "Right";
            q.optionB = "Wrong";
            q.optionC = "Other";
            q.optionD = "Another";
            q.correct = 0;
            q.explanation = "Explanation";
            bank.add(q);
        }
        when(questions.findByQuizIdOrderById(2L)).thenReturn(bank);
        ObjectMapper mapper = new ObjectMapper();
        TestService service = new TestService(support, quizzes, questions, attempts, mapper);
        assertThrows(ResponseStatusException.class, () -> service.review(jwt, 10L));
        String exam = mapper.writeValueAsString(service.exam(jwt, 10L));
        assertFalse(exam.contains("\"correct\""));
        assertFalse(exam.contains("\"explanation\""));
        Attempt result = service.submit(jwt, 10L, Map.of("11", "0", "12", "1"));
        assertEquals(1, result.score);
        assertEquals("CORRECT", result.review.get(0).get("status"));
        assertEquals("INCORRECT", result.review.get(1).get("status"));
        assertEquals("UNANSWERED", result.review.get(2).get("status"));
        assertEquals("Right", result.review.get(1).get("correctAnswer"));
        assertNotNull(result.reviewJson);
        result.review = null;
        assertEquals(3, service.review(jwt, 10L).review.size());
        assertEquals(1, service.submit(jwt, 10L, Map.of("11", "1")).score);
        user.id = 9L;
        assertThrows(ResponseStatusException.class, () -> service.review(jwt, 10L));
    }
}
