package com.mt.lms.dto;

import jakarta.validation.constraints.NotBlank;

public record PublisherDto(
        Integer publisherId,
        @NotBlank(message = "Publisher name is required") String publisherName,
        String address
) {
}
