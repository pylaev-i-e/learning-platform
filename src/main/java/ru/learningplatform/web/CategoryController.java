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
import ru.learningplatform.dto.CategoryDto.CategoryRequest;
import ru.learningplatform.dto.CategoryDto.CategoryResponse;
import ru.learningplatform.service.CategoryService;

@Tag(name = "Категории")
@RestController
@RequestMapping("/api")
public class CategoryController {
    private final CategoryService service;

    public CategoryController(CategoryService service) {
        this.service = service;
    }

    @Operation(summary = "Все категории")
    @GetMapping("/categories")
    public List<CategoryResponse> all() {
        return service.all();
    }

    @Operation(summary = "Категория")
    @GetMapping("/categories/{id}")
    public CategoryResponse get(@PathVariable @Positive Long id) {
        return service.get(id);
    }

    @Operation(summary = "Новая категория")
    @PostMapping("/categories")
    @ResponseStatus(HttpStatus.CREATED)
    public CategoryResponse create(@Valid @RequestBody CategoryRequest input) {
        return service.create(input);
    }

    @Operation(summary = "Переименование категории")
    @PutMapping("/categories/{id}")
    public CategoryResponse update(
            @PathVariable @Positive Long id,
            @Valid @RequestBody CategoryRequest input) {
        return service.update(id, input);
    }

    @Operation(summary = "Удаление категории")
    @DeleteMapping("/categories/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable @Positive Long id) {
        service.delete(id);
    }
}
