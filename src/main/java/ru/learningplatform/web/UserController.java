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
import ru.learningplatform.dto.UserDto.ProfileRequest;
import ru.learningplatform.dto.UserDto.ProfileResponse;
import ru.learningplatform.dto.UserDto.UserRequest;
import ru.learningplatform.dto.UserDto.UserResponse;
import ru.learningplatform.dto.UserDto.UserUpdateRequest;
import ru.learningplatform.service.UserService;

@Tag(name = "Пользователи и профили")
@RestController
@RequestMapping("/api")
public class UserController {
    private final UserService service;

    public UserController(UserService service) {
        this.service = service;
    }

    @Operation(summary = "Регистрация пользователя")
    @PostMapping("/users")
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse createUser(@Valid @RequestBody UserRequest input) {
        return service.createUser(input);
    }

    @Operation(summary = "Список пользователей")
    @GetMapping("/users")
    public List<UserResponse> users() {
        return service.users();
    }

    @Operation(summary = "Карточка пользователя")
    @GetMapping("/users/{id}")
    public UserResponse user(@PathVariable @Positive Long id) {
        return service.user(id);
    }

    @Operation(summary = "Изменение имени и почты")
    @PutMapping("/users/{id}")
    public UserResponse updateUser(
            @PathVariable @Positive Long id,
            @Valid @RequestBody UserUpdateRequest input) {
        return service.updateUser(id, input);
    }

    @Operation(summary = "Удаление пользователя и профиля")
    @DeleteMapping("/users/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteUser(@PathVariable @Positive Long id) {
        service.deleteUser(id);
    }

    @Operation(summary = "Создание или замена профиля")
    @PutMapping("/users/{id}/profile")
    public ProfileResponse putProfile(
            @PathVariable @Positive Long id,
            @Valid @RequestBody ProfileRequest input) {
        return service.putProfile(id, input);
    }

    @Operation(summary = "Профиль пользователя")
    @GetMapping("/users/{id}/profile")
    public ProfileResponse profile(@PathVariable @Positive Long id) {
        return service.profile(id);
    }

    @Operation(summary = "Удаление профиля")
    @DeleteMapping("/users/{id}/profile")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteProfile(@PathVariable @Positive Long id) {
        service.deleteProfile(id);
    }
}
