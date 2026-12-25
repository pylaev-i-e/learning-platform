package ru.learningplatform.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.util.List;
import java.util.Set;
import ru.learningplatform.dto.AssignmentDto.AssignmentResponse;
import ru.learningplatform.dto.CategoryDto.CategoryResponse;
import ru.learningplatform.dto.QuizDto.QuizSummary;
import ru.learningplatform.dto.TagDto.TagResponse;
import ru.learningplatform.entity.Course;
import ru.learningplatform.entity.CourseModule;
import ru.learningplatform.entity.Lesson;
import ru.learningplatform.entity.User;

public final class CourseDto {
    private CourseDto() {
    }

    @Schema(example = """
            {"title": "Основы JPA", "description": "Сохранение Java-объектов в базе данных",
             "teacherId": 1, "categoryId": 1, "tagIds": [1]}
            """)
    public record CourseRequest(
        @NotBlank @Size(max = 200) String title,
        @NotBlank @Size(max = 10000) String description,
        @NotNull @Positive Long categoryId,
        @NotNull @Positive Long teacherId,
        Set<@NotNull @Positive Long> tagIds) {
    }

    @Schema(example = """
            {"title": "Основы JPA", "description": "Работа с сущностями и связями в JPA", "categoryId": 1}
            """)
    public record CourseUpdateRequest(
        @NotBlank @Size(max = 200) String title,
        @NotBlank @Size(max = 10000) String description,
        @NotNull @Positive Long categoryId,
        @Schema(description = "Если поле отсутствует или равно null, теги сохраняются. Пустой список удаляет все теги курса.")
        Set<@NotNull @Positive Long> tagIds) {
    }

    @Schema(example = """
            {"title": "Запросы JPQL", "position": 3}
            """)
    public record ModuleRequest(@NotBlank @Size(max = 200) String title, @Positive int position) {
    }

    @Schema(example = """
            {"title": "Модули курса", "position": 3,
             "content": "В классе Course поле modules отмечено @OneToMany. У каждого модуля есть ссылка на курс."}
            """)
    public record LessonRequest(
        @NotBlank @Size(max = 200) String title,
        @Positive int position,
        @NotBlank @Size(max = 10000) String content) {
    }

    public record TeacherResponse(Long id, String name) {
    }

    public record CourseResponse(
        Long id,
        String title,
        String description,
        TeacherResponse teacher,
        CategoryResponse category,
        List<TagResponse> tags) {
        public static CourseResponse from(Course course) {
            User teacher = course.getTeacher();
            return new CourseResponse(course.getId(), course.getTitle(), course.getDescription(),
                    new TeacherResponse(teacher.getId(), teacher.getName()),
                    CategoryResponse.from(course.getCategory()),
                    course.getTags().stream().map(TagResponse::from).toList());
        }
    }

    public record CourseDetailsResponse(CourseResponse course, List<ModuleResponse> modules) {
        public static CourseDetailsResponse from(Course course) {
            return new CourseDetailsResponse(CourseResponse.from(course),
                    course.getModules().stream().map(ModuleResponse::from).toList());
        }
    }

    public record ModuleResponse(
        Long id,
        Long courseId,
        String title,
        int position,
        List<LessonResponse> lessons,
        List<QuizSummary> quizzes) {
        public static ModuleResponse from(CourseModule module) {
            return new ModuleResponse(module.getId(), module.getCourse().getId(),
                    module.getTitle(), module.getPosition(),
                    module.getLessons().stream().map(LessonResponse::from).toList(),
                    module.getQuizzes().stream().map(q -> new QuizSummary(q.getId(), q.getTitle())).toList());
        }
    }

    public record LessonResponse(
        Long id,
        Long moduleId,
        String title,
        int position,
        String content,
        List<AssignmentResponse> assignments) {
        public static LessonResponse from(Lesson lesson) {
            return new LessonResponse(lesson.getId(), lesson.getModule().getId(),
                    lesson.getTitle(), lesson.getPosition(),
                    lesson.getContent(), lesson.getAssignments().stream().map(AssignmentResponse::from).toList());
        }
    }
}
