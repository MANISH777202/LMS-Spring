package com.mt.lms.dto;

import jakarta.validation.constraints.NotBlank;

public record CategoryDto(
        Integer categoryId,
        @NotBlank(message = "Category name is required") String categoryName
) {
}
