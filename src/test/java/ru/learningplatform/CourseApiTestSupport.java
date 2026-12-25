package ru.learningplatform;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.Set;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import ru.learningplatform.dto.CategoryDto.CategoryRequest;
import ru.learningplatform.dto.CourseDto.CourseRequest;
import ru.learningplatform.dto.CourseDto.LessonRequest;
import ru.learningplatform.dto.CourseDto.ModuleRequest;
import ru.learningplatform.dto.EnrollmentDto.EnrollmentRequest;
import ru.learningplatform.dto.UserDto.UserRequest;
import ru.learningplatform.entity.Role;
import ru.learningplatform.service.CategoryService;
import ru.learningplatform.service.ContentService;
import ru.learningplatform.service.CourseService;
import ru.learningplatform.service.UserService;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
abstract class CourseApiTestSupport {
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper mapper;
    @Autowired UserService users;
    @Autowired private CategoryService categories;
    @Autowired private CourseService courses;
    @Autowired private ContentService content;
    Long teacherId;
    Long studentId;
    Long categoryId;
    Long courseId;

    void prepareUsersAndCategory() {
        String key = UUID.randomUUID().toString();
        teacherId = users.createUser(new UserRequest("Алексей", "t" + key + "@example.org", Role.TEACHER)).id();
        studentId = users.createUser(new UserRequest("Константин", "s" + key + "@example.org", Role.STUDENT)).id();
        categoryId = categories.create(new CategoryRequest(key)).id();
    }

    void prepareCourse() {
        prepareUsersAndCategory();
        courseId = courses.create(new CourseRequest("Java", "Основы", categoryId, teacherId, Set.of())).id();
    }

    long addModule() {
        return content.addModule(courseId, teacherId, new ModuleRequest("Классы", 1)).id();
    }

    long addLesson(long moduleId) {
        return content.addLesson(moduleId, teacherId, new LessonRequest("Поля", 1, "Типы полей")).id();
    }

    void enroll() throws Exception {
        create("/api/courses/" + courseId + "/enrollments", new EnrollmentRequest(studentId));
    }

    JsonNode read(String path) throws Exception {
        var response = mvc.perform(get(path)).andExpect(status().isOk()).andReturn().getResponse();
        return mapper.readTree(response.getContentAsByteArray());
    }

    JsonNode create(String path, Object body) throws Exception {
        var response = send(post(path), body).andExpect(status().isCreated()).andReturn().getResponse();
        return mapper.readTree(response.getContentAsByteArray());
    }

    ResultActions send(MockHttpServletRequestBuilder request, Object body) throws Exception {
        return mvc.perform(request.contentType("application/json").content(mapper.writeValueAsBytes(body)));
    }
}
