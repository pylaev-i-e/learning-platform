package ru.learningplatform.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.learningplatform.entity.CourseModule;

public interface CourseModuleRepository extends JpaRepository<CourseModule, Long> {
    boolean existsByCourseIdAndPosition(Long courseId, int position);
}
