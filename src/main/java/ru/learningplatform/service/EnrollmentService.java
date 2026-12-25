package ru.learningplatform.service;

import java.time.Instant;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.learningplatform.dto.CourseDto.CourseResponse;
import ru.learningplatform.dto.EnrollmentDto.EnrollmentRequest;
import ru.learningplatform.dto.EnrollmentDto.EnrollmentResponse;
import ru.learningplatform.dto.UserDto.UserResponse;
import ru.learningplatform.entity.Course;
import ru.learningplatform.entity.Enrollment;
import ru.learningplatform.entity.User;
import ru.learningplatform.repository.CourseRepository;
import ru.learningplatform.repository.EnrollmentRepository;

@Service
@Transactional(readOnly = true)
public class EnrollmentService {
    private final CourseRepository courses;
    private final EnrollmentRepository enrollments;
    private final CourseAccess access;

    public EnrollmentService(CourseRepository courses,
                             EnrollmentRepository enrollments,
                             CourseAccess access) {
        this.courses = courses;
        this.enrollments = enrollments;
        this.access = access;
    }

    @Transactional
    public EnrollmentResponse enroll(Long courseId, EnrollmentRequest input) {
        Course course = findCourse(courseId);
        User student = access.requireStudent(input.studentId());
        if (enrollments.existsByCourseIdAndStudentId(courseId, student.getId())) {
            throw ApiException.conflict("Студент уже записан на курс");
        }
        Enrollment enrollment = new Enrollment(course, student, Instant.now());
        course.getEnrollments().add(enrollment);
        student.getEnrollments().add(enrollment);
        enrollments.save(enrollment);
        return new EnrollmentResponse(enrollment.getId(), courseId, student.getId(), enrollment.getEnrolledAt());
    }

    @Transactional
    public void unsubscribe(Long courseId, Long studentId) {
        Enrollment enrollment = enrollments.findByCourseIdAndStudentId(courseId, studentId)
                .orElseThrow(() -> ApiException.notFound("Студент не записан на курс"));
        enrollment.getCourse().getEnrollments().remove(enrollment);
        enrollment.getStudent().getEnrollments().remove(enrollment);
        enrollments.delete(enrollment);
    }

    public List<UserResponse> students(Long courseId) {
        findCourse(courseId);
        return enrollments.findByCourseIdOrderById(courseId).stream()
                .map(e -> UserResponse.from(e.getStudent())).toList();
    }

    public List<CourseResponse> courses(Long studentId) {
        access.requireStudent(studentId);
        return enrollments.findByStudentIdOrderById(studentId).stream()
                .map(e -> CourseResponse.from(e.getCourse())).toList();
    }

    private Course findCourse(Long courseId) {
        return courses.findById(courseId).orElseThrow(() -> ApiException.notFound("Курс не найден"));
    }
}
