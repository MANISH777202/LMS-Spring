package com.mt.lms.dto;

import com.mt.lms.entity.IssueStatus;

import java.time.LocalDate;

public record BookIssueResponse(
        Integer issueId,
        Integer bookId,
        String bookTitle,
        Integer memberId,
        String memberName,
        LocalDate issueDate,
        LocalDate dueDate,
        LocalDate returnDate,
        IssueStatus status
) {
}
