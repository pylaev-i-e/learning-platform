package ru.learningplatform.web;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import ru.learningplatform.dto.QuizDto.QuizRequest;
import ru.learningplatform.dto.QuizDto.QuizResponse;
import ru.learningplatform.dto.QuizDto.QuizSubmissionRequest;
import ru.learningplatform.dto.QuizDto.QuizSubmissionResponse;
import ru.learningplatform.service.QuizService;

@Tag(name = "Тесты и результаты")
@RestController
@RequestMapping("/api")
public class QuizController {
    private final QuizService service;

    public QuizController(QuizService service) {
        this.service = service;
    }

    @Operation(summary = "Новый тест модуля")
    @PostMapping("/modules/{id}/quizzes")
    @ResponseStatus(HttpStatus.CREATED)
    public QuizResponse create(@PathVariable @Positive Long id, @Valid @RequestBody QuizRequest input) {
        return service.create(id, input);
    }

    @Operation(summary = "Вопросы и варианты без ключей")
    @GetMapping("/quizzes/{id}")
    public QuizResponse get(@PathVariable @Positive Long id) {
        return service.get(id);
    }

    @Operation(summary = "Замена теста вместе с вопросами")
    @PutMapping("/quizzes/{id}")
    public QuizResponse update(@PathVariable @Positive Long id, @Valid @RequestBody QuizRequest input) {
        return service.update(id, input);
    }

    @Operation(summary = "Удаление теста")
    @DeleteMapping("/quizzes/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable @Positive Long id, @RequestParam @Positive Long teacherId) {
        service.delete(id, teacherId);
    }

    @Operation(summary = "Проверка ответов и сохранение результата")
    @PostMapping("/quizzes/{id}/results")
    @ResponseStatus(HttpStatus.CREATED)
    public QuizSubmissionResponse take(
            @PathVariable @Positive Long id,
            @Valid @RequestBody QuizSubmissionRequest input) {
        return service.take(id, input);
    }

    @Operation(summary = "Все попытки по тесту")
    @GetMapping("/quizzes/{id}/results")
    public List<QuizSubmissionResponse> results(@PathVariable @Positive Long id) {
        return service.results(id);
    }

    @Operation(summary = "История студента")
    @GetMapping("/users/{id}/results")
    public List<QuizSubmissionResponse> history(@PathVariable @Positive Long id) {
        return service.history(id);
    }

    @Operation(summary = "Результат попытки")
    @GetMapping("/results/{id}")
    public QuizSubmissionResponse result(@PathVariable @Positive Long id) {
        return service.result(id);
    }
}
