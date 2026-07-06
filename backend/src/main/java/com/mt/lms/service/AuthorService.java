package com.mt.lms.service;

import com.mt.lms.dto.AuthorDto;
import com.mt.lms.entity.Author;
import com.mt.lms.exception.ResourceNotFoundException;
import com.mt.lms.repository.AuthorRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class AuthorService {

    private final AuthorRepository authorRepository;

    public AuthorDto create(AuthorDto request) {
        Author author = Author.builder().name(request.name()).bio(request.bio()).build();
        return toDto(authorRepository.save(author));
    }

    @Transactional(readOnly = true)
    public List<AuthorDto> findAll() {
        return authorRepository.findAll().stream().map(this::toDto).toList();
    }

    @Transactional(readOnly = true)
    public AuthorDto findById(Integer id) {
        return toDto(getEntity(id));
    }

    Author getEntity(Integer id) {
        return authorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Author not found with id: " + id));
    }

    private AuthorDto toDto(Author author) {
        return new AuthorDto(author.getAuthorId(), author.getName(), author.getBio());
    }
}
