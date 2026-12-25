package ru.learningplatform.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import ru.learningplatform.entity.Enrollment;

public interface EnrollmentRepository extends JpaRepository<Enrollment, Long> {
    boolean existsByCourseId(Long courseId);

    boolean existsByCourseIdAndStudentId(Long courseId, Long studentId);

    Optional<Enrollment> findByCourseIdAndStudentId(Long courseId, Long studentId);

    @EntityGraph(attributePaths = "student")
    List<Enrollment> findByCourseIdOrderById(Long courseId);

    @EntityGraph(attributePaths = {"course.teacher", "course.category", "course.tags"})
    List<Enrollment> findByStudentIdOrderById(Long studentId);
}
