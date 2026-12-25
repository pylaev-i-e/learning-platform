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
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import ru.learningplatform.dto.CourseDto.CourseResponse;
import ru.learningplatform.dto.EnrollmentDto.EnrollmentRequest;
import ru.learningplatform.dto.EnrollmentDto.EnrollmentResponse;
import ru.learningplatform.dto.UserDto.UserResponse;
import ru.learningplatform.service.EnrollmentService;

@Tag(name = "Запись на курс")
@RestController
@RequestMapping("/api")
public class EnrollmentController {
    private final EnrollmentService service;

    public EnrollmentController(EnrollmentService service) {
        this.service = service;
    }

    @Operation(summary = "Запись на курс")
    @PostMapping("/courses/{id}/enrollments")
    @ResponseStatus(HttpStatus.CREATED)
    public EnrollmentResponse enroll(
            @PathVariable @Positive Long id,
            @Valid @RequestBody EnrollmentRequest input) {
        return service.enroll(id, input);
    }

    @Operation(summary = "Отписка")
    @DeleteMapping("/courses/{id}/enrollments/{studentId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void unsubscribe(@PathVariable @Positive Long id, @PathVariable @Positive Long studentId) {
        service.unsubscribe(id, studentId);
    }

    @Operation(summary = "Студенты курса")
    @GetMapping("/courses/{id}/students")
    public List<UserResponse> students(@PathVariable @Positive Long id) {
        return service.students(id);
    }

    @Operation(summary = "Курсы студента")
    @GetMapping("/users/{id}/courses")
    public List<CourseResponse> courses(@PathVariable @Positive Long id) {
        return service.courses(id);
    }
}
