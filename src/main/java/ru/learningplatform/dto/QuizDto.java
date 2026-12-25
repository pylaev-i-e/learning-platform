package ru.learningplatform.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.time.Instant;
import java.util.List;
import ru.learningplatform.entity.Question;
import ru.learningplatform.entity.Quiz;
import ru.learningplatform.entity.QuizSubmission;

public final class QuizDto {
    private QuizDto() {
    }

    @Schema(example = """
            {
              "teacherId": 1,
              "title": "Первичный ключ",
              "questions": [
                {
                  "text": "Какой аннотацией отмечают поле первичного ключа?",
                  "options": [
                    {"text": "@Id", "correct": true},
                    {"text": "@Table", "correct": false}
                  ]
                }
              ]
            }
            """)
    public record QuizRequest(
        @NotNull @Positive Long teacherId,
        @NotBlank @Size(max = 200) String title,
        @NotEmpty List<@NotNull @Valid QuestionRequest> questions) {
    }

    public record QuestionRequest(
        @NotBlank @Size(max = 2000) String text,
        @NotNull @Size(min = 2) List<@NotNull @Valid AnswerOptionRequest> options) {
    }

    public record AnswerOptionRequest(@NotBlank @Size(max = 500) String text, @NotNull Boolean correct) {
    }

    @Schema(example = """
            {"studentId": 3, "answers": [{"questionId": 1, "optionId": 1}]}
            """)
    public record QuizSubmissionRequest(
        @NotNull @Positive Long studentId,
        @NotEmpty List<@NotNull @Valid AnswerRequest> answers) {
    }

    public record AnswerRequest(
        @NotNull @Positive Long questionId,
        @NotNull @Positive Long optionId) {
    }

    public record QuizSummary(Long id, String title) {
    }

    public record AnswerOptionResponse(Long id, String text) {
    }

    public record QuizResponse(Long id, Long moduleId, String title, List<QuestionResponse> questions) {
        public static QuizResponse from(Quiz quiz) {
            return new QuizResponse(quiz.getId(), quiz.getModule().getId(), quiz.getTitle(),
                    quiz.getQuestions().stream().map(QuestionResponse::from).toList());
        }
    }

    public record QuestionResponse(Long id, String text, List<AnswerOptionResponse> options) {
        public static QuestionResponse from(Question question) {
            return new QuestionResponse(question.getId(), question.getText(),
                    question.getOptions().stream()
                            .map(o -> new AnswerOptionResponse(o.getId(), o.getText())).toList());
        }
    }

    public record QuizSubmissionResponse(
        Long id,
        Long quizId,
        Long studentId,
        int score,
        int total,
        Instant takenAt) {
        public static QuizSubmissionResponse from(QuizSubmission result) {
            return new QuizSubmissionResponse(result.getId(), result.getQuiz().getId(), result.getStudent().getId(),
                    result.getScore(), result.getTotal(), result.getTakenAt());
        }
    }
}
