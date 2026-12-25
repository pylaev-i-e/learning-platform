package ru.learningplatform.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import ru.learningplatform.entity.Profile;
import ru.learningplatform.entity.Role;
import ru.learningplatform.entity.User;

public final class UserDto {
    private UserDto() {
    }

    @Schema(example = """
            {"name": "Алексей Белов", "email": "alex@example.org", "role": "STUDENT"}
            """)
    public record UserRequest(
        @NotBlank @Size(max = 120) String name,
        @NotBlank @Email @Size(max = 254) String email,
        @NotNull Role role) {
    }

    @Schema(example = """
            {"name": "Алексей Белов", "email": "alex.belov@example.org"}
            """)
    public record UserUpdateRequest(
        @NotBlank @Size(max = 120) String name,
        @NotBlank @Email @Size(max = 254) String email) {
    }

    @Schema(example = """
            {"bio": "Изучаю Java"}
            """)
    public record ProfileRequest(@NotBlank @Size(max = 2000) String bio) {
    }

    public record UserResponse(Long id, String name, String email, Role role) {
        public static UserResponse from(User user) {
            return new UserResponse(user.getId(), user.getName(), user.getEmail(), user.getRole());
        }
    }

    public record ProfileResponse(Long id, Long userId, String bio) {
        public static ProfileResponse from(Profile profile) {
            return new ProfileResponse(profile.getId(), profile.getUser().getId(), profile.getBio());
        }
    }
}
