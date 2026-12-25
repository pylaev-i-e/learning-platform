package ru.learningplatform;

import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import ru.learningplatform.dto.CourseDto.CourseRequest;
import ru.learningplatform.dto.CourseDto.CourseUpdateRequest;
import ru.learningplatform.dto.CourseDto.LessonRequest;
import ru.learningplatform.dto.CourseDto.ModuleRequest;
import ru.learningplatform.dto.TagDto.TagRequest;
import ru.learningplatform.service.TagService;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class CourseApiTest extends CourseApiTestSupport {
    @Autowired private TagService tags;

    @Test
    void courseCrudWithContent() throws Exception {
        prepareUsersAndCategory();
        var form = new CourseRequest("SQL", "Практика", categoryId, teacherId, Set.of());
        long id = create("/api/courses", form).get("id").asLong();
        String path = "/api/courses/" + id;
        String teacherParam = "?teacherId=" + teacherId;
        long moduleId = create(path + "/modules" + teacherParam, new ModuleRequest("Запросы", 1)).get("id").asLong();
        String lessonsPath = "/api/modules/" + moduleId + "/lessons" + teacherParam;
        long lessonId = create(lessonsPath, new LessonRequest("SELECT", 1, "Выборка")).get("id").asLong();
        send(post(lessonsPath), new LessonRequest("Дубликат", 1, "Сортировка")).andExpect(status().isConflict());
        send(put("/api/lessons/" + lessonId + teacherParam), new LessonRequest("ORDER BY", 2, "Сортировка"))
                .andExpect(status().isOk());
        var update = new CourseUpdateRequest("PostgreSQL", "Новая версия", categoryId, Set.of());
        send(put(path + teacherParam), update).andExpect(status().isOk());
        var saved = read(path);
        assertEquals("PostgreSQL", saved.at("/course/title").asText());
        assertEquals(teacherId.longValue(), saved.at("/course/teacher/id").asLong());
        assertEquals("Сортировка", saved.at("/modules/0/lessons/0/content").asText());
        mvc.perform(delete(path + teacherParam)).andExpect(status().isNoContent());
        mvc.perform(get("/api/lessons/" + lessonId)).andExpect(status().isNotFound());
    }

    @Test
    void rejectsNonPositiveIds() throws Exception {
        mvc.perform(get("/api/courses/0")).andExpect(status().isBadRequest());
        mvc.perform(get("/api/modules/-1")).andExpect(status().isBadRequest());
        mvc.perform(delete("/api/lessons/1?teacherId=-1")).andExpect(status().isBadRequest());
        mvc.perform(delete("/api/courses/1/enrollments/0")).andExpect(status().isBadRequest());
    }

    @Test
    void onlyCourseTeacherCanEditContent() throws Exception {
        prepareCourse();
        long moduleId = addModule();
        long lessonId = addLesson(moduleId);
        String asStudent = "?teacherId=" + studentId;
        String asTeacher = "?teacherId=" + teacherId;
        String coursePath = "/api/courses/" + courseId;
        String modulePath = "/api/modules/" + moduleId;
        String lessonPath = "/api/lessons/" + lessonId;
        send(put(coursePath + asStudent), new CourseUpdateRequest("SQL", "Уроки", categoryId, Set.of()))
                .andExpect(status().isForbidden());
        send(post(coursePath + "/modules" + asStudent), new ModuleRequest("SQL", 2)).andExpect(status().isForbidden());
        send(put(modulePath + asStudent), new ModuleRequest("SQL", 2)).andExpect(status().isForbidden());
        send(post(modulePath + "/lessons" + asStudent), new LessonRequest("SQL", 2, "Текст"))
                .andExpect(status().isForbidden());
        send(put(lessonPath + asStudent), new LessonRequest("SQL", 2, "Текст")).andExpect(status().isForbidden());
        mvc.perform(delete(lessonPath + asStudent)).andExpect(status().isForbidden());
        mvc.perform(delete(modulePath + asStudent)).andExpect(status().isForbidden());
        mvc.perform(delete(coursePath + asStudent)).andExpect(status().isForbidden());

        mvc.perform(delete(lessonPath + asTeacher)).andExpect(status().isNoContent());
        mvc.perform(get(lessonPath)).andExpect(status().isNotFound());
        mvc.perform(delete(modulePath + asTeacher)).andExpect(status().isNoContent());
        mvc.perform(get(modulePath)).andExpect(status().isNotFound());
        mvc.perform(delete(coursePath + asTeacher)).andExpect(status().isNoContent());
    }

    @ParameterizedTest
    @ValueSource(strings = {"/api/categories", "/api/tags"})
    void categoryAndTagCrud(String path) throws Exception {
        String name = UUID.randomUUID().toString();
        var body = mapper.createObjectNode().put("name", name);
        var created = create(path, body);
        String resource = path + "/" + created.get("id").asLong();
        assertEquals(name, read(resource).get("name").asText());
        body.put("name", name + "-2");
        send(put(resource), body).andExpect(status().isOk());
        assertEquals(name + "-2", read(resource).get("name").asText());
        mvc.perform(delete(resource)).andExpect(status().isNoContent());
        mvc.perform(get(resource)).andExpect(status().isNotFound());
    }

    @Test
    void rejectsDuplicateTagNameAndModulePosition() throws Exception {
        prepareCourse();
        addModule();
        var name = new TagRequest(UUID.randomUUID().toString());
        create("/api/tags", name);
        send(post("/api/tags"), name).andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Тег с таким названием уже существует"));
        var path = "/api/courses/" + courseId + "/modules?teacherId=" + teacherId;
        send(post(path), new ModuleRequest("Другая тема", 1)).andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("В курсе уже есть модуль с таким номером"));
    }

    @Test
    void omittedTagsAreKeptAndEmptyListClearsThem() throws Exception {
        prepareCourse();
        long tagId = tags.create(new TagRequest(UUID.randomUUID().toString())).id();
        String path = "/api/courses/" + courseId;
        String update = path + "?teacherId=" + teacherId;
        var form = mapper.createObjectNode().put("title", "SQL").put("description", "Практика")
                .put("categoryId", categoryId);
        form.putArray("tagIds").add(tagId);
        send(put(update), form).andExpect(status().isOk());

        form.remove("tagIds");
        form.put("title", "Основы SQL");
        send(put(update), form).andExpect(status().isOk());
        assertEquals(tagId, read(path).at("/course/tags/0/id").asLong());

        form.putArray("tagIds");
        send(put(update), form).andExpect(status().isOk());
        assertEquals(0, read(path).at("/course/tags").size());
    }
}
