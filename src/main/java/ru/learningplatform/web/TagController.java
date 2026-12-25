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
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import ru.learningplatform.dto.TagDto.TagRequest;
import ru.learningplatform.dto.TagDto.TagResponse;
import ru.learningplatform.service.TagService;

@Tag(name = "Теги")
@RestController
@RequestMapping("/api")
public class TagController {
    private final TagService service;

    public TagController(TagService service) {
        this.service = service;
    }

    @Operation(summary = "Все теги")
    @GetMapping("/tags")
    public List<TagResponse> all() {
        return service.all();
    }

    @Operation(summary = "Тег")
    @GetMapping("/tags/{id}")
    public TagResponse get(@PathVariable @Positive Long id) {
        return service.get(id);
    }

    @Operation(summary = "Новый тег")
    @PostMapping("/tags")
    @ResponseStatus(HttpStatus.CREATED)
    public TagResponse create(@Valid @RequestBody TagRequest input) {
        return service.create(input);
    }

    @Operation(summary = "Переименование тега")
    @PutMapping("/tags/{id}")
    public TagResponse update(
            @PathVariable @Positive Long id,
            @Valid @RequestBody TagRequest input) {
        return service.update(id, input);
    }

    @Operation(summary = "Удаление тега")
    @DeleteMapping("/tags/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable @Positive Long id) {
        service.delete(id);
    }
}
