package com.mt.lms.service;

import com.mt.lms.dto.FineResponse;
import com.mt.lms.entity.BookIssue;
import com.mt.lms.entity.Fine;
import com.mt.lms.exception.BusinessRuleException;
import com.mt.lms.exception.ResourceNotFoundException;
import com.mt.lms.repository.FineRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class FineService {

    private final FineRepository fineRepository;

    @Value("${lms.fine.rate-per-day}")
    private BigDecimal ratePerDay;

    Fine createFineForIssue(BookIssue bookIssue, long overdueDays) {
        Fine fine = Fine.builder()
                .bookIssue(bookIssue)
                .amount(ratePerDay.multiply(BigDecimal.valueOf(overdueDays)))
                .paid(false)
                .build();
        return fineRepository.save(fine);
    }

    public FineResponse markPaid(Integer fineId) {
        Fine fine = fineRepository.findById(fineId)
                .orElseThrow(() -> new ResourceNotFoundException("Fine not found with id: " + fineId));
        if (Boolean.TRUE.equals(fine.getPaid())) {
            throw new BusinessRuleException("Fine is already paid");
        }
        fine.setPaid(true);
        fine.setPaidDate(LocalDate.now());
        return toResponse(fineRepository.save(fine));
    }

    @Transactional(readOnly = true)
    public List<FineResponse> findByMemberId(Integer memberId) {
        return fineRepository.findByMemberId(memberId).stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<Integer> findMemberIdsWithPendingFines() {
        return fineRepository.findMemberIdsWithPendingFines();
    }

    private FineResponse toResponse(Fine fine) {
        BookIssue issue = fine.getBookIssue();
        return new FineResponse(
                fine.getFineId(),
                issue.getIssueId(),
                issue.getMember().getMemberId(),
                issue.getMember().getName(),
                issue.getBook().getBookId(),
                issue.getBook().getTitle(),
                fine.getAmount(),
                fine.getPaid(),
                fine.getPaidDate()
        );
    }
}
