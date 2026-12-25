package ru.learningplatform.service;

import java.time.Instant;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.learningplatform.dto.ReviewDto.ReviewRequest;
import ru.learningplatform.dto.ReviewDto.ReviewResponse;
import ru.learningplatform.entity.Course;
import ru.learningplatform.entity.CourseReview;
import ru.learningplatform.entity.User;
import ru.learningplatform.repository.CourseRepository;
import ru.learningplatform.repository.CourseReviewRepository;

@Service
@Transactional(readOnly = true)
public class ReviewService {
    private final CourseRepository courses;
    private final CourseReviewRepository reviews;
    private final CourseAccess access;

    public ReviewService(CourseRepository courses,
                         CourseReviewRepository reviews,
                         CourseAccess access) {
        this.courses = courses;
        this.reviews = reviews;
        this.access = access;
    }

    @Transactional
    public ReviewResponse createReview(Long courseId, ReviewRequest input) {
        Course course = findCourse(courseId);
        User student = access.requireEnrolledStudent(course, input.studentId());
        if (reviews.existsByCourseIdAndStudentId(courseId, student.getId())) {
            throw ApiException.conflict("Студент уже оставил отзыв об этом курсе");
        }
        CourseReview review = new CourseReview(course, student, input.rating(), input.comment(), Instant.now());
        return ReviewResponse.from(reviews.save(review));
    }

    public List<ReviewResponse> getCourseReviews(Long courseId) {
        findCourse(courseId);
        return reviews.findByCourseIdOrderById(courseId).stream().map(ReviewResponse::from).toList();
    }

    public ReviewResponse getReview(Long reviewId) {
        return ReviewResponse.from(findCourseReview(reviewId));
    }

    @Transactional
    public ReviewResponse editReview(Long reviewId, ReviewRequest input) {
        CourseReview review = requireReviewAuthor(reviewId, input.studentId());
        review.update(input.rating(), input.comment());
        return ReviewResponse.from(review);
    }

    @Transactional
    public void deleteReview(Long reviewId, Long studentId) {
        CourseReview review = requireReviewAuthor(reviewId, studentId);
        reviews.delete(review);
    }

    private CourseReview requireReviewAuthor(Long reviewId, Long studentId) {
        CourseReview review = findCourseReview(reviewId);
        if (!review.getStudent().getId().equals(studentId)) {
            throw ApiException.forbidden("Изменить или удалить отзыв может только его автор");
        }
        return review;
    }

    private Course findCourse(Long courseId) {
        return courses.findById(courseId).orElseThrow(() -> ApiException.notFound("Курс не найден"));
    }

    private CourseReview findCourseReview(Long reviewId) {
        return reviews.findById(reviewId).orElseThrow(() -> ApiException.notFound("Отзыв не найден"));
    }
}
