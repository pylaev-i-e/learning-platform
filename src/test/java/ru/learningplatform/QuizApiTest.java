package ru.learningplatform;

import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ru.learningplatform.dto.QuizDto.AnswerOptionRequest;
import ru.learningplatform.dto.QuizDto.AnswerRequest;
import ru.learningplatform.dto.QuizDto.QuestionRequest;
import ru.learningplatform.dto.QuizDto.QuizRequest;
import ru.learningplatform.dto.QuizDto.QuizSubmissionRequest;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class QuizApiTest extends CourseApiTestSupport {
    private long moduleId;

    @BeforeEach
    void setUp() {
        prepareCourse();
        moduleId = addModule();
    }

    @Test
    void quizHidesKeysAndPersistsResults() throws Exception {
        enroll();
        var question = new QuestionRequest("Ключ?",
                List.of(new AnswerOptionRequest("@Id", true), new AnswerOptionRequest("@id", false)));
        var form = new QuizRequest(teacherId, "Тест", List.of(question));
        var quiz = create("/api/modules/" + moduleId + "/quizzes", form);
        String path = "/api/quizzes/" + quiz.get("id").asLong();
        var savedQuestion = read(path).at("/questions/0");
        assertEquals("Тест", read("/api/modules/" + moduleId).at("/quizzes/0/title").asText());
        assertEquals("@Id", savedQuestion.at("/options/0/text").asText());
        assertEquals("@id", savedQuestion.at("/options/1/text").asText());
        assertFalse(savedQuestion.at("/options/0").has("correct"));
        long questionId = savedQuestion.get("id").asLong();
        long correctOptionId = savedQuestion.at("/options/0/id").asLong();
        var answer = new AnswerRequest(questionId, correctOptionId);
        var result = create(path + "/results", new QuizSubmissionRequest(studentId, List.of(answer)));
        assertEquals(1, result.get("score").asInt());
        assertEquals(1, read(path + "/results").size());
        assertEquals(1, read("/api/users/" + studentId + "/results").at("/0/total").asInt());
        send(put(path), form).andExpect(status().isConflict());
        mvc.perform(delete(path + "?teacherId=" + teacherId)).andExpect(status().isConflict());
        mvc.perform(delete("/api/courses/" + courseId + "/enrollments/" + studentId)).andExpect(status().isNoContent());
        assertEquals(1, read("/api/users/" + studentId + "/results").at("/0/score").asInt());
    }

    @Test
    void scoresAnswersByQuestionId() throws Exception {
        enroll();
        var options = List.of(new AnswerOptionRequest("Да", true), new AnswerOptionRequest("Нет", false));
        var questions = List.of(new QuestionRequest("Set хранит уникальные элементы?", options),
                new QuestionRequest("List допускает повторения?", options));
        var quiz = create("/api/modules/" + moduleId + "/quizzes", new QuizRequest(teacherId, "Коллекции", questions));
        String path = "/api/quizzes/" + quiz.get("id").asLong() + "/results";
        long first = quiz.at("/questions/0/id").asLong();
        long second = quiz.at("/questions/1/id").asLong();
        long yes = quiz.at("/questions/0/options/0/id").asLong();
        long no = quiz.at("/questions/1/options/1/id").asLong();

        var wrongQuestion = List.of(new AnswerRequest(first, no), new AnswerRequest(second, yes));
        send(post(path), new QuizSubmissionRequest(studentId, wrongQuestion)).andExpect(status().isBadRequest());
        var answers = List.of(new AnswerRequest(second, no), new AnswerRequest(first, yes));
        var result = create(path, new QuizSubmissionRequest(studentId, answers));
        assertEquals(1, result.get("score").asInt());
        assertEquals(2, result.get("total").asInt());
        assertEquals(1, read(path).size());
    }

    @Test
    void replacesQuestionsBeforeFirstAttempt() throws Exception {
        var question = new QuestionRequest("Ключ?",
                List.of(new AnswerOptionRequest("@Id", true), new AnswerOptionRequest("@Table", false)));
        var form = new QuizRequest(teacherId, "Тест", List.of(question));
        var quiz = create("/api/modules/" + moduleId + "/quizzes", form);
        String path = "/api/quizzes/" + quiz.get("id").asLong();
        var replacement = new QuestionRequest("Как задать таблицу?",
                List.of(new AnswerOptionRequest("@Table", true), new AnswerOptionRequest("@Id", false)));
        var changed = new QuizRequest(teacherId, "Таблица", List.of(replacement));
        send(put(path), changed).andExpect(status().isOk())
                .andExpect(jsonPath("$.questions[0].options[0].id").isNumber());
        var loaded = read(path);
        assertEquals(1, loaded.get("questions").size());
        assertEquals("Как задать таблицу?", loaded.at("/questions/0/text").asText());
        mvc.perform(delete(path + "?teacherId=" + studentId)).andExpect(status().isForbidden());
        mvc.perform(delete(path + "?teacherId=" + teacherId)).andExpect(status().isNoContent());
        mvc.perform(get(path)).andExpect(status().isNotFound());
    }
}
