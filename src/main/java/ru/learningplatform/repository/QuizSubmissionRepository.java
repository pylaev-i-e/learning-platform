package ru.learningplatform.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import ru.learningplatform.entity.QuizSubmission;

public interface QuizSubmissionRepository extends JpaRepository<QuizSubmission, Long> {
    boolean existsByQuizId(Long quizId);

    List<QuizSubmission> findByStudentIdOrderById(Long studentId);

    List<QuizSubmission> findByQuizIdOrderById(Long quizId);
}
