package ru.learningplatform.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.learningplatform.entity.Lesson;

public interface LessonRepository extends JpaRepository<Lesson, Long> {
    boolean existsByModuleIdAndPosition(Long moduleId, int position);
}
