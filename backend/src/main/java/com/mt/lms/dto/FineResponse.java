package com.mt.lms.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record FineResponse(
        Integer fineId,
        Integer issueId,
        Integer memberId,
        String memberName,
        Integer bookId,
        String bookTitle,
        BigDecimal amount,
        Boolean paid,
        LocalDate paidDate
) {
}
