package ru.learningplatform.service;

import java.util.List;
import org.junit.jupiter.api.Test;
import ru.learningplatform.dto.QuizDto.AnswerOptionRequest;
import ru.learningplatform.dto.QuizDto.QuestionRequest;
import static org.junit.jupiter.api.Assertions.assertThrows;

class QuizGraderTest {
    @Test
    void rejectsQuestionWithoutCorrectAnswer() {
        var question = new QuestionRequest("Как обозначить первичный ключ?",
                List.of(new AnswerOptionRequest("@Table", false), new AnswerOptionRequest("@Column", false)));
        assertThrows(ApiException.class, () -> QuizGrader.checkOptions(question));
    }

    @Test
    void rejectsTwoCorrectAnswers() {
        var question = new QuestionRequest("Как обозначить первичный ключ?",
                List.of(new AnswerOptionRequest("@Id", true), new AnswerOptionRequest("@Table", true)));
        assertThrows(ApiException.class, () -> QuizGrader.checkOptions(question));
    }
}
