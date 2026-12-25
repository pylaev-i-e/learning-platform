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
import ru.learningplatform.dto.AssignmentDto.AssignmentRequest;
import ru.learningplatform.dto.AssignmentDto.AssignmentResponse;
import ru.learningplatform.dto.AssignmentDto.GradeRequest;
import ru.learningplatform.dto.AssignmentDto.SubmissionRequest;
import ru.learningplatform.dto.AssignmentDto.SubmissionResponse;
import ru.learningplatform.service.AssignmentService;

@Tag(name = "Задания и решения")
@RestController
@RequestMapping("/api")
public class AssignmentController {
    private final AssignmentService service;

    public AssignmentController(AssignmentService service) {
        this.service = service;
    }

    @Operation(summary = "Выдача задания к уроку")
    @PostMapping("/lessons/{id}/assignments")
    @ResponseStatus(HttpStatus.CREATED)
    public AssignmentResponse create(
            @PathVariable @Positive Long id,
            @Valid @RequestBody AssignmentRequest input) {
        return service.create(id, input);
    }

    @Operation(summary = "Задание")
    @GetMapping("/assignments/{id}")
    public AssignmentResponse get(@PathVariable @Positive Long id) {
        return service.get(id);
    }

    @Operation(summary = "Изменение задания",
            description = "После первой сдачи можно менять только срок и максимальный балл.")
    @PutMapping("/assignments/{id}")
    public AssignmentResponse update(
            @PathVariable @Positive Long id,
            @Valid @RequestBody AssignmentRequest input) {
        return service.update(id, input);
    }

    @Operation(summary = "Удаление задания")
    @DeleteMapping("/assignments/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable @Positive Long id, @RequestParam @Positive Long teacherId) {
        service.delete(id, teacherId);
    }

    @Operation(summary = "Задания на курсах студента")
    @GetMapping("/users/{id}/assignments")
    public List<AssignmentResponse> forStudent(@PathVariable @Positive Long id) {
        return service.forStudent(id);
    }

    @Operation(summary = "Отправка работы")
    @PostMapping("/assignments/{id}/submissions")
    @ResponseStatus(HttpStatus.CREATED)
    public SubmissionResponse submit(
            @PathVariable @Positive Long id,
            @Valid @RequestBody SubmissionRequest input) {
        return service.submit(id, input);
    }

    @Operation(summary = "Работы по заданию")
    @GetMapping("/assignments/{id}/submissions")
    public List<SubmissionResponse> submissionsForAssignment(@PathVariable @Positive Long id) {
        return service.submissionsForAssignment(id);
    }

    @Operation(summary = "Работы студента с оценками")
    @GetMapping("/users/{id}/submissions")
    public List<SubmissionResponse> submissionsForStudent(@PathVariable @Positive Long id) {
        return service.submissionsForStudent(id);
    }

    @Operation(summary = "Решение и оценка")
    @GetMapping("/submissions/{id}")
    public SubmissionResponse submission(@PathVariable @Positive Long id) {
        return service.submission(id);
    }

    @Operation(summary = "Выставление или изменение оценки")
    @PutMapping("/submissions/{id}/grade")
    public SubmissionResponse grade(
            @PathVariable @Positive Long id,
            @Valid @RequestBody GradeRequest input) {
        return service.grade(id, input);
    }
}
