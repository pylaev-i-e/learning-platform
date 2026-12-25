package ru.learningplatform.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import ru.learningplatform.entity.Course;

public interface CourseRepository extends JpaRepository<Course, Long> {
    // Уроки читаем отдельно в транзакции, чтобы не загружать два списка одним JOIN.
    @EntityGraph(attributePaths = {"modules", "teacher", "category"})
    Optional<Course> findDetailedById(Long id);

    @EntityGraph(attributePaths = {"teacher", "category", "tags"})
    List<Course> findAllByOrderById();
}
