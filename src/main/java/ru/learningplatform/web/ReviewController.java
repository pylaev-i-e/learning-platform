package ru.learningplatform.web;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import ru.learningplatform.dto.ReviewDto.ReviewRequest;
import ru.learningplatform.dto.ReviewDto.ReviewResponse;
import ru.learningplatform.service.ReviewService;

@Tag(name = "Отзывы")
@RestController
@RequestMapping("/api")
public class ReviewController {
    private final ReviewService service;

    public ReviewController(ReviewService service) {
        this.service = service;
    }

    @Operation(summary = "Добавление отзыва")
    @PostMapping("/courses/{id}/reviews")
    @ResponseStatus(HttpStatus.CREATED)
    public ReviewResponse createReview(
            @PathVariable @Positive Long id,
            @Valid @RequestBody ReviewRequest input) {
        return service.createReview(id, input);
    }

    @Operation(summary = "Отзывы курса")
    @GetMapping("/courses/{id}/reviews")
    public List<ReviewResponse> getCourseReviews(@PathVariable @Positive Long id) {
        return service.getCourseReviews(id);
    }

    @Operation(summary = "Отзыв")
    @GetMapping("/reviews/{id}")
    public ReviewResponse getReview(@PathVariable @Positive Long id) {
        return service.getReview(id);
    }

    @Operation(summary = "Изменение отзыва")
    @PutMapping("/reviews/{id}")
    public ReviewResponse editReview(
            @PathVariable @Positive Long id,
            @Valid @RequestBody ReviewRequest input) {
        return service.editReview(id, input);
    }

    @Operation(summary = "Удаление отзыва")
    @DeleteMapping("/reviews/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteReview(@PathVariable @Positive Long id, @RequestParam @Positive Long studentId) {
        service.deleteReview(id, studentId);
    }
}
