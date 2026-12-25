package ru.learningplatform.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import ru.learningplatform.entity.Submission;

public interface SubmissionRepository extends JpaRepository<Submission, Long> {
    boolean existsByAssignmentId(Long assignmentId);

    boolean existsByAssignmentIdAndScoreGreaterThan(Long assignmentId, int score);

    boolean existsByAssignmentIdAndStudentId(Long assignmentId, Long studentId);

    List<Submission> findByAssignmentIdOrderById(Long assignmentId);

    List<Submission> findByStudentIdOrderById(Long studentId);
}
