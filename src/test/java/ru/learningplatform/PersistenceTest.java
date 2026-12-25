package ru.learningplatform;

import jakarta.persistence.EntityManager;
import java.util.Set;
import org.hibernate.Hibernate;
import org.hibernate.LazyInitializationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import ru.learningplatform.dto.CourseDto.CourseRequest;
import ru.learningplatform.dto.CourseDto.CourseUpdateRequest;
import ru.learningplatform.dto.CourseDto.LessonRequest;
import ru.learningplatform.dto.CourseDto.ModuleRequest;
import ru.learningplatform.entity.Category;
import ru.learningplatform.entity.Course;
import ru.learningplatform.entity.CourseModule;
import ru.learningplatform.entity.Lesson;
import ru.learningplatform.entity.Role;
import ru.learningplatform.entity.Tag;
import ru.learningplatform.entity.User;
import ru.learningplatform.repository.CourseRepository;
import ru.learningplatform.service.ContentService;
import ru.learningplatform.service.CourseAccess;
import ru.learningplatform.service.CourseService;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DataJpaTest(showSql = false)
@ActiveProfiles("test")
@Import({CourseService.class, ContentService.class, CourseAccess.class})
class PersistenceTest {
    @Autowired private EntityManager em;
    @Autowired private CourseRepository courses;
    @Autowired private CourseService service;
    @Autowired private ContentService content;
    private final User teacher = new User("Алексей", "teacher@example.org", Role.TEACHER);
    private final Category category = new Category("Программирование");
    private final Tag tag = new Tag("JPA");
    private final Course course = new Course("Hibernate", "Практика", category, teacher);
    private final CourseModule module = course.addModule("Аннотации", 1);
    private final Lesson lesson = module.addLesson("Связи", 1, "OneToMany");

    @BeforeEach
    void saveCourse() {
        em.persist(teacher);
        em.persist(category);
        em.persist(tag);
        course.getTags().add(tag);
        courses.saveAndFlush(course);
        // Следующее чтение должно получить данные из базы, а не из кеша Hibernate.
        em.clear();
    }

    @Test
    void savesModulesLessonsAndTags() {
        var saved = courses.findById(course.getId()).orElseThrow();
        var savedModule = saved.getModules().getFirst();
        assertEquals(module.getId(), savedModule.getId());
        assertEquals(lesson.getId(), savedModule.getLessons().getFirst().getId());
        assertEquals(tag.getId(), saved.getTags().iterator().next().getId());
    }

    @Test
    void detachedCourseCannotLoadModules() {
        var detached = courses.findById(course.getId()).orElseThrow();
        em.clear();
        assertFalse(Hibernate.isInitialized(detached.getModules()));
        assertThrows(LazyInitializationException.class, () -> detached.getModules().size());
    }

    @Test
    void entityGraphLoadsModules() {
        var loaded = courses.findDetailedById(course.getId()).orElseThrow();
        em.clear();
        assertTrue(Hibernate.isInitialized(loaded.getModules()));
        assertEquals(module.getId(), loaded.getModules().getFirst().getId());
    }

    @Test
    void clearingCourseTagsKeepsTagInDatabase() {
        service.update(course.getId(), teacher.getId(), new CourseUpdateRequest("JPA", "Новая программа",
                category.getId(), Set.of()));
        em.flush();
        em.clear();
        var saved = service.get(course.getId()).course();
        assertEquals("JPA", saved.title());
        assertTrue(saved.tags().isEmpty());
        assertNotNull(em.find(Tag.class, tag.getId()));
    }

    @Test
    void changingCategoryKeepsTeacherAndTags() {
        var databases = new Category("Базы данных");
        em.persist(databases);

        var request = new CourseUpdateRequest("SQL", "Практика", databases.getId(), null);
        service.update(course.getId(), teacher.getId(), request);
        em.flush();
        em.clear();

        var saved = service.get(course.getId()).course();
        assertEquals(teacher.getId(), saved.teacher().id());
        assertEquals(databases.getId(), saved.category().id());
        assertEquals(tag.getId(), saved.tags().getFirst().id());
    }

    @Test
    void addedLessonAppearsInCourse() {
        var newModule = content.addModule(course.getId(), teacher.getId(), new ModuleRequest("Выборка", 2));
        var addedLesson = content.addLesson(newModule.id(), teacher.getId(), new LessonRequest("SQL", 1, "SELECT"));
        var courseDetails = service.get(course.getId());
        assertEquals(addedLesson.id(), courseDetails.modules().getLast().lessons().getFirst().id());
    }

    @Test
    void teacherAndCategoryTrackCourse() {
        var managedTeacher = em.find(User.class, teacher.getId());
        var managedCategory = em.find(Category.class, category.getId());
        assertEquals(1, managedTeacher.getCoursesTaught().size());
        assertEquals(1, managedCategory.getCourses().size());
        var request = new CourseRequest("SQL", "Практика", category.getId(), teacher.getId(), Set.of());
        Long id = service.create(request).id();
        assertEquals(2, managedTeacher.getCoursesTaught().size());
        assertEquals(2, managedCategory.getCourses().size());
        service.delete(id, teacher.getId());
        assertEquals(1, managedTeacher.getCoursesTaught().size());
        assertEquals(1, managedCategory.getCourses().size());
    }

    @Test
    void cascadeDeleteKeepsSharedEntities() {
        service.delete(course.getId(), teacher.getId());
        em.flush();
        em.clear();
        assertFalse(courses.existsById(course.getId()));
        assertNull(em.find(CourseModule.class, module.getId()));
        assertNull(em.find(Lesson.class, lesson.getId()));
        assertNotNull(em.find(Tag.class, tag.getId()));
        assertNotNull(em.find(User.class, teacher.getId()));
        assertNotNull(em.find(Category.class, category.getId()));
    }
}
