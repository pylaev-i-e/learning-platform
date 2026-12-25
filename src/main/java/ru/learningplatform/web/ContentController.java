package ru.learningplatform.web;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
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
import ru.learningplatform.dto.CourseDto.LessonRequest;
import ru.learningplatform.dto.CourseDto.LessonResponse;
import ru.learningplatform.dto.CourseDto.ModuleRequest;
import ru.learningplatform.dto.CourseDto.ModuleResponse;
import ru.learningplatform.service.ContentService;

@Tag(name = "Модули и уроки")
@RestController
@RequestMapping("/api")
public class ContentController {
    private final ContentService service;

    public ContentController(ContentService service) {
        this.service = service;
    }

    @Operation(summary = "Добавление модуля в курс")
    @PostMapping("/courses/{id}/modules")
    @ResponseStatus(HttpStatus.CREATED)
    public ModuleResponse addModule(
            @PathVariable @Positive Long id,
            @RequestParam @Positive Long teacherId,
            @Valid @RequestBody ModuleRequest input) {
        return service.addModule(id, teacherId, input);
    }

    @Operation(summary = "Модуль с уроками и тестами")
    @GetMapping("/modules/{id}")
    public ModuleResponse module(@PathVariable @Positive Long id) {
        return service.module(id);
    }

    @Operation(summary = "Изменение модуля")
    @PutMapping("/modules/{id}")
    public ModuleResponse updateModule(
            @PathVariable @Positive Long id,
            @RequestParam @Positive Long teacherId,
            @Valid @RequestBody ModuleRequest input) {
        return service.updateModule(id, teacherId, input);
    }

    @Operation(summary = "Удаление модуля")
    @DeleteMapping("/modules/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteModule(@PathVariable @Positive Long id, @RequestParam @Positive Long teacherId) {
        service.deleteModule(id, teacherId);
    }

    @Operation(summary = "Добавление урока в модуль")
    @PostMapping("/modules/{id}/lessons")
    @ResponseStatus(HttpStatus.CREATED)
    public LessonResponse addLesson(
            @PathVariable @Positive Long id,
            @RequestParam @Positive Long teacherId,
            @Valid @RequestBody LessonRequest input) {
        return service.addLesson(id, teacherId, input);
    }

    @Operation(summary = "Урок с заданиями")
    @GetMapping("/lessons/{id}")
    public LessonResponse lesson(@PathVariable @Positive Long id) {
        return service.lesson(id);
    }

    @Operation(summary = "Изменение урока")
    @PutMapping("/lessons/{id}")
    public LessonResponse updateLesson(
            @PathVariable @Positive Long id,
            @RequestParam @Positive Long teacherId,
            @Valid @RequestBody LessonRequest input) {
        return service.updateLesson(id, teacherId, input);
    }

    @Operation(summary = "Удаление урока")
    @DeleteMapping("/lessons/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteLesson(@PathVariable @Positive Long id, @RequestParam @Positive Long teacherId) {
        service.deleteLesson(id, teacherId);
    }
}
