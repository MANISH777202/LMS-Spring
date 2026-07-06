package com.mt.lms.service;

import com.mt.lms.dto.PublisherDto;
import com.mt.lms.entity.Publisher;
import com.mt.lms.exception.ResourceNotFoundException;
import com.mt.lms.repository.PublisherRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class PublisherService {

    private final PublisherRepository publisherRepository;

    public PublisherDto create(PublisherDto request) {
        Publisher publisher = Publisher.builder()
                .publisherName(request.publisherName())
                .address(request.address())
                .build();
        return toDto(publisherRepository.save(publisher));
    }

    @Transactional(readOnly = true)
    public List<PublisherDto> findAll() {
        return publisherRepository.findAll().stream().map(this::toDto).toList();
    }

    @Transactional(readOnly = true)
    public PublisherDto findById(Integer id) {
        return toDto(getEntity(id));
    }

    Publisher getEntity(Integer id) {
        return publisherRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Publisher not found with id: " + id));
    }

    private PublisherDto toDto(Publisher publisher) {
        return new PublisherDto(publisher.getPublisherId(), publisher.getPublisherName(), publisher.getAddress());
    }
}
