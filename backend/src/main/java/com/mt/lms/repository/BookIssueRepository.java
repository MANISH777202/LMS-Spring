package com.mt.lms.repository;

import com.mt.lms.entity.BookIssue;
import com.mt.lms.entity.IssueStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface BookIssueRepository extends JpaRepository<BookIssue, Integer> {

    List<BookIssue> findByStatus(IssueStatus status);

    List<BookIssue> findByStatusAndDueDateBefore(IssueStatus status, LocalDate date);

    List<BookIssue> findByMember_MemberId(Integer memberId);

    long countByMember_MemberIdAndStatus(Integer memberId, IssueStatus status);

    long countByBook_BookIdAndStatus(Integer bookId, IssueStatus status);
}
