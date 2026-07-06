package com.mt.lms.service;

import com.mt.lms.dto.BookIssueResponse;
import com.mt.lms.dto.IssueRequest;
import com.mt.lms.entity.Book;
import com.mt.lms.entity.BookIssue;
import com.mt.lms.entity.IssueStatus;
import com.mt.lms.entity.Member;
import com.mt.lms.entity.MemberStatus;
import com.mt.lms.exception.BusinessRuleException;
import com.mt.lms.exception.ResourceNotFoundException;
import com.mt.lms.repository.BookIssueRepository;
import com.mt.lms.repository.BookRepository;
import com.mt.lms.repository.MemberRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class BookIssueService {

    private final BookIssueRepository bookIssueRepository;
    private final BookRepository bookRepository;
    private final MemberRepository memberRepository;
    private final FineService fineService;

    @Value("${lms.loan.period-days}")
    private int loanPeriodDays;

    @Value("${lms.loan.max-books-per-member}")
    private int maxBooksPerMember;

    public BookIssueResponse issueBook(IssueRequest request) {
        Book book = bookRepository.findById(request.bookId())
                .orElseThrow(() -> new ResourceNotFoundException("Book not found with id: " + request.bookId()));
        Member member = memberRepository.findById(request.memberId())
                .orElseThrow(() -> new ResourceNotFoundException("Member not found with id: " + request.memberId()));

        if (member.getStatus() != MemberStatus.ACTIVE) {
            throw new BusinessRuleException("Member is not active and cannot borrow books");
        }
        if (book.getAvailableCopies() <= 0) {
            throw new BusinessRuleException("No available copies for book: " + book.getTitle());
        }

        long currentlyIssued = bookIssueRepository.countByMember_MemberIdAndStatus(member.getMemberId(), IssueStatus.ISSUED);
        if (currentlyIssued >= maxBooksPerMember) {
            throw new BusinessRuleException("Member has reached the maximum borrow limit of " + maxBooksPerMember + " books");
        }

        LocalDate issueDate = LocalDate.now();
        BookIssue bookIssue = BookIssue.builder()
                .book(book)
                .member(member)
                .issueDate(issueDate)
                .dueDate(issueDate.plusDays(loanPeriodDays))
                .status(IssueStatus.ISSUED)
                .build();

        book.setAvailableCopies(book.getAvailableCopies() - 1);
        bookRepository.save(book);

        return toResponse(bookIssueRepository.save(bookIssue));
    }

    public BookIssueResponse returnBook(Integer issueId) {
        BookIssue bookIssue = getEntity(issueId);
        if (bookIssue.getStatus() == IssueStatus.RETURNED) {
            throw new BusinessRuleException("Book has already been returned for this issue");
        }

        LocalDate returnDate = LocalDate.now();
        bookIssue.setReturnDate(returnDate);
        bookIssue.setStatus(IssueStatus.RETURNED);

        Book book = bookIssue.getBook();
        book.setAvailableCopies(book.getAvailableCopies() + 1);
        bookRepository.save(book);

        if (returnDate.isAfter(bookIssue.getDueDate())) {
            long overdueDays = ChronoUnit.DAYS.between(bookIssue.getDueDate(), returnDate);
            fineService.createFineForIssue(bookIssue, overdueDays);
        }

        return toResponse(bookIssueRepository.save(bookIssue));
    }

    @Transactional(readOnly = true)
    public BookIssueResponse findById(Integer issueId) {
        return toResponse(getEntity(issueId));
    }

    @Transactional(readOnly = true)
    public List<BookIssueResponse> findCurrentlyIssued() {
        return bookIssueRepository.findByStatus(IssueStatus.ISSUED).stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<BookIssueResponse> findOverdue() {
        return bookIssueRepository.findByStatusAndDueDateBefore(IssueStatus.ISSUED, LocalDate.now())
                .stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<BookIssueResponse> findByMemberId(Integer memberId) {
        return bookIssueRepository.findByMember_MemberId(memberId).stream().map(this::toResponse).toList();
    }

    private BookIssue getEntity(Integer issueId) {
        return bookIssueRepository.findById(issueId)
                .orElseThrow(() -> new ResourceNotFoundException("Book issue not found with id: " + issueId));
    }

    private BookIssueResponse toResponse(BookIssue bookIssue) {
        return new BookIssueResponse(
                bookIssue.getIssueId(),
                bookIssue.getBook().getBookId(),
                bookIssue.getBook().getTitle(),
                bookIssue.getMember().getMemberId(),
                bookIssue.getMember().getName(),
                bookIssue.getIssueDate(),
                bookIssue.getDueDate(),
                bookIssue.getReturnDate(),
                bookIssue.getStatus()
        );
    }
}
