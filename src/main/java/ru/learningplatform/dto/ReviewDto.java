package ru.learningplatform.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.time.Instant;
import ru.learningplatform.entity.CourseReview;

public final class ReviewDto {
    private ReviewDto() {
    }

    @Schema(example = """
            {"studentId": 3, "rating": 4, "comment": "Не хватило примера с @OneToMany."}
            """)
    public record ReviewRequest(
        @NotNull @Positive Long studentId,
        @Min(1) @Max(5) int rating,
        @NotBlank @Size(max = 10000) String comment) {
    }

    public record ReviewResponse(
        Long id,
        Long courseId,
        Long studentId,
        int rating,
        String comment,
        Instant createdAt) {
        public static ReviewResponse from(CourseReview review) {
            return new ReviewResponse(review.getId(), review.getCourse().getId(), review.getStudent().getId(),
                    review.getRating(), review.getComment(), review.getCreatedAt());
        }
    }
}
