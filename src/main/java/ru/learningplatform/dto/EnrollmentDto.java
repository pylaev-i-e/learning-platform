package ru.learningplatform.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.time.Instant;

public final class EnrollmentDto {
    private EnrollmentDto() {
    }

    @Schema(example = """
            {"studentId": 3}
            """)
    public record EnrollmentRequest(@NotNull @Positive Long studentId) {
    }

    public record EnrollmentResponse(Long id, Long courseId, Long studentId, Instant enrolledAt) {
    }
}
