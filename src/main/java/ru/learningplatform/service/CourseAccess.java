package ru.learningplatform.service;

import org.springframework.stereotype.Component;
import ru.learningplatform.entity.Course;
import ru.learningplatform.entity.Role;
import ru.learningplatform.entity.User;
import ru.learningplatform.repository.EnrollmentRepository;
import ru.learningplatform.repository.UserRepository;

@Component
public class CourseAccess {
    private final UserRepository users;
    private final EnrollmentRepository enrollments;

    public CourseAccess(UserRepository users, EnrollmentRepository enrollments) {
        this.users = users;
        this.enrollments = enrollments;
    }

    public User findUser(Long userId) {
        return users.findById(userId).orElseThrow(() -> ApiException.notFound("Пользователь не найден"));
    }

    public User requireTeacher(Long userId) {
        User user = findUser(userId);
        if (user.getRole() != Role.TEACHER) {
            throw ApiException.forbidden("Вести курс может только преподаватель");
        }
        return user;
    }

    public void checkCourseTeacher(Course course, Long teacherId) {
        if (!course.getTeacher().getId().equals(teacherId)) {
            throw ApiException.forbidden("Нужен преподаватель этого курса");
        }
    }

    public User requireStudent(Long userId) {
        User user = findUser(userId);
        if (user.getRole() != Role.STUDENT) {
            throw ApiException.forbidden("Нужен пользователь с ролью студента");
        }
        return user;
    }

    public User requireEnrolledStudent(Course course, Long studentId) {
        User user = requireStudent(studentId);
        if (!enrollments.existsByCourseIdAndStudentId(course.getId(), studentId)) {
            throw ApiException.forbidden("Студент не записан на курс");
        }
        return user;
    }
}
