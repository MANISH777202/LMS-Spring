package com.mt.lms.dto;

import jakarta.validation.constraints.NotBlank;

public record AuthorDto(
        Integer authorId,
        @NotBlank(message = "Author name is required") String name,
        String bio
) {
}
