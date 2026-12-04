package com.platform.ecom.category.service;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;

import com.platform.ecom.category.dto.CategoryPublicResponseDto;
import com.platform.ecom.category.entity.Category;
import com.platform.ecom.category.entity.CategoryStatus;
import com.platform.ecom.category.repository.CategoryRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class
CategoryPublicService {

    private final CategoryRepository categoryRepository;

    // GET ALL APPROVED CATEGORIES
    public List<CategoryPublicResponseDto> getCategories() {

        return categoryRepository
                .findAllByStatusOrderByNameAsc(CategoryStatus.APPROVED)
                .stream()
                .map(this::mapToDto)
                .toList();
    }

    // GET ONE APPROVED CATEGORY BY SLUG
    public CategoryPublicResponseDto getCategory(String categorySlug) {

        Category category = categoryRepository
                .findBySlugAndStatus(
                        categorySlug,
                        CategoryStatus.APPROVED
                )
                .orElseThrow(() ->
                        new EntityNotFoundException("Category not found.")
                );

        return mapToDto(category);
    }

    // ENTITY TO PUBLIC RESPONSE DTO
    private CategoryPublicResponseDto mapToDto(Category category) {

        return new CategoryPublicResponseDto(
                category.getId(),
                category.getName(),
                category.getSlug()
        );
    }
}
