package com.mt.lms.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record BookRequest(
        @NotBlank(message = "Title is required") String title,
        @NotBlank(message = "ISBN is required") String isbn,
        @NotNull(message = "Author id is required") Integer authorId,
        @NotNull(message = "Category id is required") Integer categoryId,
        @NotNull(message = "Publisher id is required") Integer publisherId,
        @NotNull(message = "Total copies is required") @Min(value = 1, message = "Total copies must be at least 1") Integer totalCopies
) {
}
