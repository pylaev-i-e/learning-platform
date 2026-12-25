package ru.learningplatform.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.learningplatform.dto.CourseDto.LessonRequest;
import ru.learningplatform.dto.CourseDto.LessonResponse;
import ru.learningplatform.dto.CourseDto.ModuleRequest;
import ru.learningplatform.dto.CourseDto.ModuleResponse;
import ru.learningplatform.entity.Course;
import ru.learningplatform.entity.CourseModule;
import ru.learningplatform.entity.Lesson;
import ru.learningplatform.repository.CourseModuleRepository;
import ru.learningplatform.repository.CourseRepository;
import ru.learningplatform.repository.LessonRepository;

@Service
@Transactional(readOnly = true)
public class ContentService {
    private final CourseRepository courses;
    private final CourseModuleRepository modules;
    private final LessonRepository lessons;
    private final CourseAccess access;

    public ContentService(CourseRepository courses,
                          CourseModuleRepository modules,
                          LessonRepository lessons,
                          CourseAccess access) {
        this.courses = courses;
        this.modules = modules;
        this.lessons = lessons;
        this.access = access;
    }

    @Transactional
    public ModuleResponse addModule(Long courseId, Long teacherId, ModuleRequest input) {
        Course course = courses.findById(courseId)
                .orElseThrow(() -> ApiException.notFound("Курс не найден"));
        access.checkCourseTeacher(course, teacherId);
        checkModulePosition(courseId, input.position());
        CourseModule module = course.addModule(input.title().strip(), input.position());
        return ModuleResponse.from(modules.save(module));
    }

    public ModuleResponse module(Long moduleId) {
        return ModuleResponse.from(findCourseModule(moduleId));
    }

    @Transactional
    public ModuleResponse updateModule(Long moduleId, Long teacherId, ModuleRequest input) {
        CourseModule module = findCourseModule(moduleId);
        access.checkCourseTeacher(module.getCourse(), teacherId);
        if (module.getPosition() != input.position()) {
            checkModulePosition(module.getCourse().getId(), input.position());
        }
        module.update(input.title().strip(), input.position());
        return ModuleResponse.from(module);
    }

    @Transactional
    public void deleteModule(Long moduleId, Long teacherId) {
        CourseModule module = findCourseModule(moduleId);
        Course course = module.getCourse();
        access.checkCourseTeacher(course, teacherId);
        // orphanRemoval удалит модуль и его содержимое при синхронизации с базой.
        course.getModules().remove(module);
    }

    @Transactional
    public LessonResponse addLesson(Long moduleId, Long teacherId, LessonRequest input) {
        CourseModule module = findCourseModule(moduleId);
        access.checkCourseTeacher(module.getCourse(), teacherId);
        checkLessonPosition(moduleId, input.position());
        Lesson lesson = module.addLesson(input.title().strip(), input.position(), input.content());
        return LessonResponse.from(lessons.save(lesson));
    }

    public LessonResponse lesson(Long lessonId) {
        return LessonResponse.from(findLesson(lessonId));
    }

    @Transactional
    public LessonResponse updateLesson(Long lessonId, Long teacherId, LessonRequest input) {
        Lesson lesson = findLesson(lessonId);
        access.checkCourseTeacher(lesson.getModule().getCourse(), teacherId);
        if (lesson.getPosition() != input.position()) {
            checkLessonPosition(lesson.getModule().getId(), input.position());
        }
        lesson.update(input.title().strip(), input.position(), input.content());
        return LessonResponse.from(lesson);
    }

    @Transactional
    public void deleteLesson(Long lessonId, Long teacherId) {
        Lesson lesson = findLesson(lessonId);
        CourseModule module = lesson.getModule();
        access.checkCourseTeacher(module.getCourse(), teacherId);
        module.getLessons().remove(lesson);
    }

    private void checkModulePosition(Long courseId, int position) {
        if (modules.existsByCourseIdAndPosition(courseId, position)) {
            throw ApiException.conflict("В курсе уже есть модуль с таким номером");
        }
    }

    private void checkLessonPosition(Long moduleId, int position) {
        if (lessons.existsByModuleIdAndPosition(moduleId, position)) {
            throw ApiException.conflict("В модуле уже есть урок с таким номером");
        }
    }

    private CourseModule findCourseModule(Long moduleId) {
        return modules.findById(moduleId).orElseThrow(() -> ApiException.notFound("Модуль не найден"));
    }

    private Lesson findLesson(Long lessonId) {
        return lessons.findById(lessonId).orElseThrow(() -> ApiException.notFound("Урок не найден"));
    }
}
