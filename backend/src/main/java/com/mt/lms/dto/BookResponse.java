package com.mt.lms.dto;

public record BookResponse(
        Integer bookId,
        String title,
        String isbn,
        String authorName,
        String categoryName,
        String publisherName,
        Integer totalCopies,
        Integer availableCopies
) {
}
