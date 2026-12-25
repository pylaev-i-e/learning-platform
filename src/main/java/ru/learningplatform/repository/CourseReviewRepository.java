package ru.learningplatform.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import ru.learningplatform.entity.CourseReview;

public interface CourseReviewRepository extends JpaRepository<CourseReview, Long> {
    boolean existsByCourseId(Long courseId);

    boolean existsByCourseIdAndStudentId(Long courseId, Long studentId);

    List<CourseReview> findByCourseIdOrderById(Long courseId);
}
