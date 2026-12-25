package ru.learningplatform.config;

import jakarta.persistence.EntityManager;
import java.time.Instant;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import ru.learningplatform.entity.Assignment;
import ru.learningplatform.entity.Category;
import ru.learningplatform.entity.Course;
import ru.learningplatform.entity.CourseReview;
import ru.learningplatform.entity.Enrollment;
import ru.learningplatform.entity.Profile;
import ru.learningplatform.entity.Quiz;
import ru.learningplatform.entity.QuizSubmission;
import ru.learningplatform.entity.Role;
import ru.learningplatform.entity.Submission;
import ru.learningplatform.entity.Tag;
import ru.learningplatform.entity.User;

@Component
@org.springframework.context.annotation.Profile("dev")
public class DemoData implements CommandLineRunner {
    private final EntityManager em;

    public DemoData(EntityManager em) {
        this.em = em;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (em.createQuery("select count(u) from User u", Long.class).getSingleResult() > 0) {
            return;
        }

        var teacher = new User("Алексей", "alexey@example.org", Role.TEACHER);
        var student = new User("Константин", "konstantin@example.org", Role.STUDENT);
        em.persist(teacher);
        em.persist(student);
        em.persist(new User("Евгений", "evgeny@example.org", Role.STUDENT));
        em.persist(new Profile(teacher, "Преподаю Java и SQL."));

        var category = new Category("Базы данных");
        em.persist(category);
        addHibernateCourse(category, teacher, student);

        var sqlCourse = new Course("Основы SQL", "Выборка и фильтрация данных", category, teacher);
        sqlCourse.addModule("Выборка данных", 1).addLesson("Условие WHERE", 1,
                "Курсы преподавателя с ID 1 можно найти запросом SELECT title FROM courses WHERE teacher_id = 1;");
        em.persist(sqlCourse);
    }

    private void addHibernateCourse(Category category, User teacher, User student) {
        var javaTag = new Tag("Java");
        em.persist(javaTag);
        var course = new Course("Основы Hibernate", "Работа с сущностями и связями", category, teacher);
        course.getTags().add(javaTag);
        var module = course.addModule("Сущности и связи", 1);
        var lesson = module.addLesson("Первичный ключ", 1,
                "Аннотация @Id отмечает поле первичного ключа. @GeneratedValue задаёт генерацию его значения.");
        module.addLesson("Связь с преподавателем", 2,
                "Один преподаватель ведёт несколько курсов. В классе Course поле teacher отмечено @ManyToOne.");
        course.addModule("Получение данных", 2).addLesson("Ленивая загрузка", 1,
                "При ленивой загрузке Hibernate запрашивает модули курса при первом обращении к списку.");

        var assignment = new Assignment(lesson, "Генерация первичного ключа",
                "Надо объявить поле id типа Long и настроить автоматическую генерацию значения.", null, 10);
        lesson.getAssignments().add(assignment);
        var quiz = new Quiz(module, "Аннотации JPA");
        var question = quiz.addQuestion("Какая аннотация задаёт первичный ключ?");
        question.addOption("@Id", true);
        question.addOption("@Table", false);
        module.getQuizzes().add(quiz);
        em.persist(course);

        var now = Instant.now();
        em.persist(new Enrollment(course, student, now));
        var submission = new Submission(assignment, student, "@Id @GeneratedValue Long id;", now);
        submission.grade(10, null);
        em.persist(submission);
        em.persist(new QuizSubmission(quiz, student, 1, 1, now));
        em.persist(new CourseReview(course, student, 5, "Разобрался, где ставить @ManyToOne.", now));
    }
}
