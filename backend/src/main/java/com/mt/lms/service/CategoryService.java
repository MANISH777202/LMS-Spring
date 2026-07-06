package com.mt.lms.service;

import com.mt.lms.dto.CategoryDto;
import com.mt.lms.entity.Category;
import com.mt.lms.exception.ResourceNotFoundException;
import com.mt.lms.repository.CategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class CategoryService {

    private final CategoryRepository categoryRepository;

    public CategoryDto create(CategoryDto request) {
        Category category = Category.builder().categoryName(request.categoryName()).build();
        return toDto(categoryRepository.save(category));
    }

    @Transactional(readOnly = true)
    public List<CategoryDto> findAll() {
        return categoryRepository.findAll().stream().map(this::toDto).toList();
    }

    @Transactional(readOnly = true)
    public CategoryDto findById(Integer id) {
        return toDto(getEntity(id));
    }

    Category getEntity(Integer id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + id));
    }

    private CategoryDto toDto(Category category) {
        return new CategoryDto(category.getCategoryId(), category.getCategoryName());
    }
}
