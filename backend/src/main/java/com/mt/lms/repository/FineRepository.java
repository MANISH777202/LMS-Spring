package com.mt.lms.repository;

import com.mt.lms.entity.Fine;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface FineRepository extends JpaRepository<Fine, Integer> {

    Optional<Fine> findByBookIssue_IssueId(Integer issueId);

    @Query("SELECT f FROM Fine f WHERE f.bookIssue.member.memberId = :memberId")
    List<Fine> findByMemberId(@Param("memberId") Integer memberId);

    @Query("SELECT DISTINCT f.bookIssue.member.memberId FROM Fine f WHERE f.paid = false")
    List<Integer> findMemberIdsWithPendingFines();
}
