package com.mt.lms.dto;

import jakarta.validation.constraints.NotNull;

public record IssueRequest(
        @NotNull(message = "Book id is required") Integer bookId,
        @NotNull(message = "Member id is required") Integer memberId
) {
}
