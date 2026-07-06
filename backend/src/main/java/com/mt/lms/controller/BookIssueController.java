package com.mt.lms.controller;

import com.mt.lms.dto.BookIssueResponse;
import com.mt.lms.dto.IssueRequest;
import com.mt.lms.service.BookIssueService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/issues")
@RequiredArgsConstructor
public class BookIssueController {

    private final BookIssueService bookIssueService;

    @PostMapping
    public ResponseEntity<BookIssueResponse> issueBook(@Valid @RequestBody IssueRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(bookIssueService.issueBook(request));
    }

    @PutMapping("/{id}/return")
    public ResponseEntity<BookIssueResponse> returnBook(@PathVariable Integer id) {
        return ResponseEntity.ok(bookIssueService.returnBook(id));
    }

    @GetMapping("/{id}")
    public ResponseEntity<BookIssueResponse> findById(@PathVariable Integer id) {
        return ResponseEntity.ok(bookIssueService.findById(id));
    }

    @GetMapping
    public ResponseEntity<List<BookIssueResponse>> findCurrentlyIssued() {
        return ResponseEntity.ok(bookIssueService.findCurrentlyIssued());
    }

    @GetMapping("/overdue")
    public ResponseEntity<List<BookIssueResponse>> findOverdue() {
        return ResponseEntity.ok(bookIssueService.findOverdue());
    }

    @GetMapping("/member/{memberId}")
    public ResponseEntity<List<BookIssueResponse>> findByMember(@PathVariable Integer memberId) {
        return ResponseEntity.ok(bookIssueService.findByMemberId(memberId));
    }
}
