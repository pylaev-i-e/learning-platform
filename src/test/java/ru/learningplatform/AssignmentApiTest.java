package ru.learningplatform;

import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ru.learningplatform.dto.AssignmentDto.AssignmentRequest;
import ru.learningplatform.dto.AssignmentDto.GradeRequest;
import ru.learningplatform.dto.AssignmentDto.SubmissionRequest;
import ru.learningplatform.dto.UserDto.UserRequest;
import ru.learningplatform.entity.Role;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class AssignmentApiTest extends CourseApiTestSupport {
    private long lessonId;

    @BeforeEach
    void setUp() {
        prepareCourse();
        long moduleId = addModule();
        lessonId = addLesson(moduleId);
    }

    private long createAssignment() throws Exception {
        var assignment = new AssignmentRequest(teacherId, "Класс", "Описать поля", null, 10);
        return create("/api/lessons/" + lessonId + "/assignments", assignment).get("id").asLong();
    }

    private long submitWork(long assignmentId) throws Exception {
        enroll();
        var solution = new SubmissionRequest(studentId, "private Long id");
        return create("/api/assignments/" + assignmentId + "/submissions", solution).get("id").asLong();
    }

    @Test
    void onlyEnrolledStudentCanSubmitOnce() throws Exception {
        long assignmentId = createAssignment();
        var solution = new SubmissionRequest(studentId, "private Long id");
        String path = "/api/assignments/" + assignmentId + "/submissions";
        send(post(path), solution).andExpect(status().isForbidden());

        enroll();
        assertEquals(assignmentId, read("/api/users/" + studentId + "/assignments").at("/0/id").asLong());
        create(path, solution);
        send(post(path), solution).andExpect(status().isConflict());
    }

    @Test
    void teacherGradesWorkWithinScoreLimit() throws Exception {
        long assignmentId = createAssignment();
        long submissionId = submitWork(assignmentId);
        String gradePath = "/api/submissions/" + submissionId + "/grade";
        send(put(gradePath), new GradeRequest(studentId, 8, null)).andExpect(status().isForbidden());
        send(put(gradePath), new GradeRequest(teacherId, 11, null)).andExpect(status().isBadRequest());
        send(put(gradePath), new GradeRequest(teacherId, 8, "Принято")).andExpect(status().isOk());

        assertEquals(8, read("/api/assignments/" + assignmentId + "/submissions").at("/0/score").asInt());
        assertEquals("Принято", read("/api/users/" + studentId + "/submissions").at("/0/feedback").asText());
        var smallerLimit = new AssignmentRequest(teacherId, "Класс", "Описать поля", null, 7);
        send(put("/api/assignments/" + assignmentId), smallerLimit).andExpect(status().isConflict());
    }

    @Test
    void firstSubmissionLocksAssignmentText() throws Exception {
        long assignmentId = createAssignment();
        submitWork(assignmentId);
        String path = "/api/assignments/" + assignmentId;
        var newTitle = new AssignmentRequest(teacherId, "Таблица", "Описать поля", null, 10);
        var newDescription = new AssignmentRequest(teacherId, "Класс", "Описать связи", null, 10);
        send(put(path), newTitle).andExpect(status().isConflict());
        send(put(path), newDescription).andExpect(status().isConflict());
        var saved = read(path);
        assertEquals("Класс", saved.get("title").asText());
        assertEquals("Описать поля", saved.get("description").asText());

        var newLimit = new AssignmentRequest(teacherId, "Класс", "Описать поля", null, 15);
        send(put(path), newLimit).andExpect(status().isOk());
        assertEquals(15, read(path).get("maxScore").asInt());
    }

    @Test
    void submissionPreventsDeletingAssignmentAndCourse() throws Exception {
        long assignmentId = createAssignment();
        submitWork(assignmentId);
        mvc.perform(delete("/api/assignments/" + assignmentId + "?teacherId=" + teacherId))
                .andExpect(status().isConflict());
        mvc.perform(delete("/api/courses/" + courseId + "/enrollments/" + studentId)).andExpect(status().isNoContent());
        mvc.perform(delete("/api/courses/" + courseId + "?teacherId=" + teacherId)).andExpect(status().isConflict());
    }

    @Test
    void unsubscribingKeepsGradeAndStudentRole() throws Exception {
        long submissionId = submitWork(createAssignment());
        send(put("/api/submissions/" + submissionId + "/grade"), new GradeRequest(teacherId, 8, null))
                .andExpect(status().isOk());
        mvc.perform(delete("/api/courses/" + courseId + "/enrollments/" + studentId)).andExpect(status().isNoContent());
        var changeRole = new UserRequest("Константин", users.user(studentId).email(), Role.TEACHER);
        send(put("/api/users/" + studentId), changeRole).andExpect(status().isBadRequest());
        send(put("/api/submissions/" + submissionId + "/grade"), new GradeRequest(studentId, 10, null))
                .andExpect(status().isForbidden());

        assertEquals(8, read("/api/users/" + studentId + "/submissions").at("/0/score").asInt());
        assertEquals(8, read("/api/submissions/" + submissionId).get("score").asInt());
    }

    @Test
    void assignmentCrudRejectsAnotherTeacher() throws Exception {
        long otherTeacherId = users.createUser(new UserRequest("Олег",
                UUID.randomUUID() + "@example.org", Role.TEACHER)).id();
        String path = "/api/lessons/" + lessonId + "/assignments";
        send(post(path), new AssignmentRequest(otherTeacherId, "Тема", "Описание", null, 5))
                .andExpect(status().isForbidden());
        var assignment = create(path, new AssignmentRequest(teacherId, "Тема", "Описание", null, 5));
        String endpoint = "/api/assignments/" + assignment.get("id").asLong();
        send(put(endpoint), new AssignmentRequest(teacherId, "Новая тема", "Надо перечислить поля", null, 15))
                .andExpect(status().isOk());
        assertEquals("Надо перечислить поля", read(endpoint).get("description").asText());
        mvc.perform(delete(endpoint)).andExpect(status().isBadRequest());
        mvc.perform(delete(endpoint + "?teacherId=" + otherTeacherId)).andExpect(status().isForbidden());
        mvc.perform(delete(endpoint + "?teacherId=" + teacherId)).andExpect(status().isNoContent());
        mvc.perform(get(endpoint)).andExpect(status().isNotFound());
    }

    @Test
    void rejectsLateSubmission() throws Exception {
        enroll();
        var assignment = new AssignmentRequest(teacherId, "Класс", "Описать поля", Instant.EPOCH, 10);
        long assignmentId = create("/api/lessons/" + lessonId + "/assignments", assignment).get("id").asLong();
        send(post("/api/assignments/" + assignmentId + "/submissions"), new SubmissionRequest(studentId, "Long id"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Срок сдачи задания истёк"));
        assertTrue(read("/api/users/" + studentId + "/submissions").isEmpty());
    }
}
