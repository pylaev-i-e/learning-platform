package ru.learningplatform.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import ru.learningplatform.entity.Assignment;

public interface AssignmentRepository extends JpaRepository<Assignment, Long> {
    @Query("select a from Assignment a join a.lesson.module.course.enrollments e "
            + "where e.student.id = :studentId order by a.dueDate, a.id")
    List<Assignment> forStudent(Long studentId);
}
