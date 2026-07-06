package com.mt.lms.controller;

import com.mt.lms.dto.FineResponse;
import com.mt.lms.service.FineService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/fines")
@RequiredArgsConstructor
public class FineController {

    private final FineService fineService;

    @GetMapping("/{memberId}")
    public ResponseEntity<List<FineResponse>> findByMember(@PathVariable Integer memberId) {
        return ResponseEntity.ok(fineService.findByMemberId(memberId));
    }

    @GetMapping("/pending/members")
    public ResponseEntity<List<Integer>> findMemberIdsWithPendingFines() {
        return ResponseEntity.ok(fineService.findMemberIdsWithPendingFines());
    }

    @PutMapping("/{fineId}/pay")
    public ResponseEntity<FineResponse> markPaid(@PathVariable Integer fineId) {
        return ResponseEntity.ok(fineService.markPaid(fineId));
    }
}
