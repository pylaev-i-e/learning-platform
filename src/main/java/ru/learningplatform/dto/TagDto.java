package ru.learningplatform.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import ru.learningplatform.entity.Tag;

public final class TagDto {
    private TagDto() {
    }

    @Schema(example = """
            {"name": "SQL"}
            """)
    public record TagRequest(@NotBlank @Size(max = 100) String name) {
    }

    public record TagResponse(Long id, String name) {
        public static TagResponse from(Tag tag) {
            return new TagResponse(tag.getId(), tag.getName());
        }
    }
}
