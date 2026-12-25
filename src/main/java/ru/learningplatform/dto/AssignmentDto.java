package ru.learningplatform.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import java.time.Instant;
import ru.learningplatform.entity.Assignment;
import ru.learningplatform.entity.Submission;

public final class AssignmentDto {
    private AssignmentDto() {
    }

    @Schema(example = """
            {"teacherId": 1, "title": "Генерация первичного ключа",
             "description": "Надо объявить поле id типа Long и настроить автоматическую генерацию значения.", "maxScore": 10}
            """)
    public record AssignmentRequest(
        @NotNull @Positive Long teacherId,
        @NotBlank @Size(max = 200) String title,
        @NotBlank @Size(max = 10000) String description,
        Instant dueDate,
        @Positive int maxScore) {
    }

    @Schema(example = """
            {"studentId": 3, "content": "@Id @GeneratedValue Long id;"}
            """)
    public record SubmissionRequest(
        @NotNull @Positive Long studentId,
        @NotBlank @Size(max = 10000) String content) {
    }

    @Schema(example = """
            {"teacherId": 1, "score": 10}
            """)
    public record GradeRequest(
        @NotNull @Positive Long teacherId,
        @NotNull @PositiveOrZero Integer score,
        @Size(max = 10000) String feedback) {
    }

    public record AssignmentResponse(
        Long id,
        Long lessonId,
        String title,
        String description,
        Instant dueDate,
        int maxScore) {
        public static AssignmentResponse from(Assignment assignment) {
            return new AssignmentResponse(assignment.getId(), assignment.getLesson().getId(), assignment.getTitle(),
                    assignment.getDescription(), assignment.getDueDate(), assignment.getMaxScore());
        }
    }

    public record SubmissionResponse(
        Long id,
        Long assignmentId,
        Long studentId,
        String content,
        Instant submittedAt,
        Integer score,
        String feedback) {
        public static SubmissionResponse from(Submission submission) {
            return new SubmissionResponse(submission.getId(), submission.getAssignment().getId(),
                    submission.getStudent().getId(), submission.getContent(), submission.getSubmittedAt(),
                    submission.getScore(), submission.getFeedback());
        }
    }
}
