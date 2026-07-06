package com.mt.lms.controller;

import com.mt.lms.dto.PublisherDto;
import com.mt.lms.service.PublisherService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/publishers")
@RequiredArgsConstructor
public class PublisherController {

    private final PublisherService publisherService;

    @PostMapping
    public ResponseEntity<PublisherDto> create(@Valid @RequestBody PublisherDto request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(publisherService.create(request));
    }

    @GetMapping
    public ResponseEntity<List<PublisherDto>> findAll() {
        return ResponseEntity.ok(publisherService.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<PublisherDto> findById(@PathVariable Integer id) {
        return ResponseEntity.ok(publisherService.findById(id));
    }
}
