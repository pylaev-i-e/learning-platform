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
import ru.learningplatform.dto.CourseDto.CourseDetailsResponse;
import ru.learningplatform.dto.CourseDto.CourseRequest;
import ru.learningplatform.dto.CourseDto.CourseResponse;
import ru.learningplatform.dto.CourseDto.CourseUpdateRequest;
import ru.learningplatform.service.CourseService;

@Tag(name = "Курсы")
@RestController
@RequestMapping("/api")
public class CourseController {
    private final CourseService service;

    public CourseController(CourseService service) {
        this.service = service;
    }

    @Operation(summary = "Создание курса")
    @PostMapping("/courses")
    @ResponseStatus(HttpStatus.CREATED)
    public CourseResponse create(@Valid @RequestBody CourseRequest input) {
        return service.create(input);
    }

    @Operation(summary = "Каталог курсов")
    @GetMapping("/courses")
    public List<CourseResponse> all() {
        return service.all();
    }

    @Operation(summary = "Карточка и программа курса")
    @GetMapping("/courses/{id}")
    public CourseDetailsResponse get(@PathVariable @Positive Long id) {
        return service.get(id);
    }

    @Operation(summary = "Изменение курса")
    @PutMapping("/courses/{id}")
    public CourseResponse update(
            @PathVariable @Positive Long id,
            @RequestParam @Positive Long teacherId,
            @Valid @RequestBody CourseUpdateRequest input) {
        return service.update(id, teacherId, input);
    }

    @Operation(summary = "Удаление курса с программой")
    @DeleteMapping("/courses/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable @Positive Long id, @RequestParam @Positive Long teacherId) {
        service.delete(id, teacherId);
    }
}
