package ru.learningplatform;

import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import ru.learningplatform.dto.CourseDto.CourseRequest;
import ru.learningplatform.dto.EnrollmentDto.EnrollmentRequest;
import ru.learningplatform.dto.ReviewDto.ReviewRequest;
import ru.learningplatform.dto.UserDto.ProfileRequest;
import ru.learningplatform.dto.UserDto.UserRequest;
import ru.learningplatform.dto.UserDto.UserUpdateRequest;
import ru.learningplatform.entity.Role;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class UserApiTest extends CourseApiTestSupport {
    @Test
    void userCrudAndProfile() throws Exception {
        String email = UUID.randomUUID() + "@example.org";
        var form = new UserRequest("Олег", email, Role.STUDENT);
        long id = create("/api/users", form).get("id").asLong();
        String path = "/api/users/" + id;
        send(put(path), new UserUpdateRequest("Олег Иванов", email)).andExpect(status().isOk());
        assertEquals("Олег Иванов", read(path).get("name").asText());
        send(put(path + "/profile"), new ProfileRequest("Студент")).andExpect(status().isOk());
        send(put(path + "/profile"), new ProfileRequest("Выпускник")).andExpect(status().isOk());
        assertEquals("Выпускник", read(path + "/profile").get("bio").asText());
        send(post("/api/users"), form).andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Пользователь с таким email уже существует"));
        mvc.perform(delete(path)).andExpect(status().isNoContent());
        mvc.perform(get(path)).andExpect(status().isNotFound());
        mvc.perform(get(path + "/profile")).andExpect(status().isNotFound());
    }

    @Test
    void validatesRequestAndRole() throws Exception {
        prepareCourse();
        send(post("/api/users"), new UserRequest(" ", "не почта", Role.STUDENT)).andExpect(status().isBadRequest());
        send(post("/api/courses"), new CourseRequest("Java", "Основы", categoryId, studentId, Set.of()))
                .andExpect(status().isForbidden());
        send(post("/api/courses/" + courseId + "/enrollments"), new EnrollmentRequest(teacherId))
                .andExpect(status().isForbidden());
        mvc.perform(get("/api/courses/999999999")).andExpect(status().isNotFound());
    }

    @Test
    void enrollAndUnsubscribe() throws Exception {
        prepareCourse();
        enroll();
        send(post("/api/courses/" + courseId + "/enrollments"), new EnrollmentRequest(studentId))
                .andExpect(status().isConflict());
        assertEquals(studentId.longValue(), read("/api/courses/" + courseId + "/students").at("/0/id").asLong());
        assertEquals(courseId.longValue(), read("/api/users/" + studentId + "/courses").at("/0/id").asLong());
        mvc.perform(delete("/api/courses/" + courseId + "?teacherId=" + teacherId)).andExpect(status().isConflict());
        mvc.perform(delete("/api/courses/" + courseId + "/enrollments/" + studentId)).andExpect(status().isNoContent());
        assertTrue(read("/api/users/" + studentId + "/courses").isEmpty());
    }

    @Test
    void onlyAuthorCanChangeReview() throws Exception {
        prepareCourse();
        enroll();
        String path = "/api/courses/" + courseId + "/reviews";
        var form = new ReviewRequest(studentId, 4, "Полезно");
        long id = create(path, form).get("id").asLong();
        send(post(path), form).andExpect(status().isConflict());
        long otherStudentId = users.createUser(new UserRequest("Евгений",
                UUID.randomUUID() + "@example.org", Role.STUDENT)).id();
        send(put("/api/reviews/" + id), new ReviewRequest(otherStudentId, 1, "Чужой отзыв"))
                .andExpect(status().isForbidden());
        mvc.perform(delete("/api/reviews/" + id + "?studentId=" + otherStudentId))
                .andExpect(status().isForbidden());
        send(put("/api/reviews/" + id), new ReviewRequest(studentId, 5, "Хорошая практика"))
                .andExpect(status().isOk());
        assertEquals(5, read(path).at("/0/rating").asInt());
        mvc.perform(delete("/api/reviews/" + id)).andExpect(status().isBadRequest());
        mvc.perform(delete("/api/reviews/" + id + "?studentId=" + teacherId)).andExpect(status().isForbidden());
        mvc.perform(delete("/api/reviews/" + id + "?studentId=" + studentId)).andExpect(status().isNoContent());
        assertTrue(read(path).isEmpty());
    }
}
