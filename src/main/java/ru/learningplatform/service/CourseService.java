package ru.learningplatform.service;

import java.util.List;
import java.util.Set;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.learningplatform.dto.CourseDto.CourseDetailsResponse;
import ru.learningplatform.dto.CourseDto.CourseRequest;
import ru.learningplatform.dto.CourseDto.CourseResponse;
import ru.learningplatform.dto.CourseDto.CourseUpdateRequest;
import ru.learningplatform.entity.Category;
import ru.learningplatform.entity.Course;
import ru.learningplatform.entity.Tag;
import ru.learningplatform.repository.CategoryRepository;
import ru.learningplatform.repository.CourseRepository;
import ru.learningplatform.repository.CourseReviewRepository;
import ru.learningplatform.repository.EnrollmentRepository;
import ru.learningplatform.repository.TagRepository;

@Service
@Transactional(readOnly = true)
public class CourseService {
    private final CourseRepository courses;
    private final CategoryRepository categories;
    private final TagRepository tags;
    private final EnrollmentRepository enrollments;
    private final CourseReviewRepository reviews;
    private final CourseAccess access;

    public CourseService(CourseRepository courses,
                         CategoryRepository categories,
                         TagRepository tags,
                         EnrollmentRepository enrollments,
                         CourseReviewRepository reviews,
                         CourseAccess access) {
        this.courses = courses;
        this.categories = categories;
        this.tags = tags;
        this.enrollments = enrollments;
        this.reviews = reviews;
        this.access = access;
    }

    @Transactional
    public CourseResponse create(CourseRequest input) {
        Course course = new Course(input.title().strip(), input.description(),
                findCategory(input.categoryId()), access.requireTeacher(input.teacherId()));
        course.getTeacher().getCoursesTaught().add(course);
        course.getCategory().getCourses().add(course);
        replaceTags(course, input.tagIds());
        courses.save(course);
        return CourseResponse.from(course);
    }

    public List<CourseResponse> all() {
        return courses.findAllByOrderById().stream().map(CourseResponse::from).toList();
    }

    public CourseDetailsResponse get(Long id) {
        Course course = courses.findDetailedById(id).orElseThrow(() -> ApiException.notFound("Курс не найден"));
        return CourseDetailsResponse.from(course);
    }

    @Transactional
    public CourseResponse update(Long id, Long teacherId, CourseUpdateRequest input) {
        Course course = findCourse(id);
        access.checkCourseTeacher(course, teacherId);
        course.update(input.title().strip(), input.description(), findCategory(input.categoryId()));
        replaceTags(course, input.tagIds());
        return CourseResponse.from(course);
    }

    @Transactional
    public void delete(Long id, Long teacherId) {
        Course course = findCourse(id);
        access.checkCourseTeacher(course, teacherId);
        if (enrollments.existsByCourseId(id) || reviews.existsByCourseId(id)) {
            throw ApiException.conflict("У курса есть студенты или отзывы");
        }
        course.getCategory().getCourses().remove(course);
        course.getTeacher().getCoursesTaught().remove(course);
        courses.delete(course);
    }

    private void replaceTags(Course course, Set<Long> ids) {
        if (ids == null) {
            return;
        }
        course.getTags().clear();
        for (Long id : ids) {
            course.getTags().add(findTag(id));
        }
    }

    private Category findCategory(Long id) {
        return categories.findById(id).orElseThrow(() -> ApiException.notFound("Категория не найдена"));
    }

    private Course findCourse(Long id) {
        return courses.findById(id).orElseThrow(() -> ApiException.notFound("Курс не найден"));
    }

    private Tag findTag(Long id) {
        return tags.findById(id).orElseThrow(() -> ApiException.notFound("Тег не найден"));
    }
}
