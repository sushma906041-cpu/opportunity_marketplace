package com.platform.ecom.category.controller;


import com.platform.ecom.category.dto.request.CreateCategoryRequest;
import com.platform.ecom.category.dto.request.ReviewCategoryRequest;
import com.platform.ecom.category.dto.request.UpdateCategoryRequest;
import com.platform.ecom.category.dto.response.CategoryPublicResponseDto;
import com.platform.ecom.category.dto.response.CategoryResponseDto;
import com.platform.ecom.category.service.CategoryService;
import com.platform.ecom.website.website.access.WebsiteRequestResolver;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/categories")
public class CategoryController {

    private final CategoryService categoryService;
    private final WebsiteRequestResolver websiteRequestResolver;

    // CREATE
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CategoryResponseDto createCategory(
            @Valid @RequestBody CreateCategoryRequest request,
            HttpServletRequest httpRequest,
            Authentication authentication
    ) {

        Long websiteId =
                websiteRequestResolver.getWebsiteId(httpRequest);

        return categoryService.createCategory(
                websiteId,
                request,
                authentication
        );
    }

    // GET ALL
    @GetMapping
    public List<CategoryResponseDto> getCategories(
            HttpServletRequest httpRequest,
            Authentication authentication
    ) {

        Long websiteId =
                websiteRequestResolver.getWebsiteId(httpRequest);

        return categoryService.getCategories(
                websiteId,
                authentication
        );
    }

    // GET MY CATEGORIES
    @GetMapping("/mine")
    public List<CategoryResponseDto> getMyCategories(
            HttpServletRequest httpRequest,
            Authentication authentication
    ) {

        Long websiteId =
                websiteRequestResolver.getWebsiteId(httpRequest);

        return categoryService.getMyCategories(
                websiteId,
                authentication
        );
    }

    // GET BY ID
    @GetMapping("/{categoryId}")
    public CategoryResponseDto getCategory(
            @PathVariable Long categoryId,
            HttpServletRequest httpRequest,
            Authentication authentication
    ) {

        Long websiteId =
                websiteRequestResolver.getWebsiteId(httpRequest);

        return categoryService.getCategory(
                websiteId,
                categoryId,
                authentication
        );
    }

    // UPDATE
    @PutMapping("/{categoryId}")
    public CategoryResponseDto updateCategory(
            @PathVariable Long categoryId,
            @Valid @RequestBody UpdateCategoryRequest request,
            HttpServletRequest httpRequest,
            Authentication authentication
    ) {

        Long websiteId =
                websiteRequestResolver.getWebsiteId(httpRequest);

        return categoryService.updateCategory(
                websiteId,
                categoryId,
                request,
                authentication
        );
    }

    // APPROVE
    @PatchMapping("/{categoryId}/approve")
    public CategoryResponseDto approveCategory(
            @PathVariable Long categoryId,
            HttpServletRequest httpRequest,
            Authentication authentication
    ) {

        Long websiteId =
                websiteRequestResolver.getWebsiteId(httpRequest);

        return categoryService.approveCategory(
                websiteId,
                categoryId,
                authentication
        );
    }

    // REJECT
    @PatchMapping("/{categoryId}/reject")
    public CategoryResponseDto rejectCategory(
            @PathVariable Long categoryId,
            @Valid @RequestBody ReviewCategoryRequest request,
            HttpServletRequest httpRequest,
            Authentication authentication
    ) {

        Long websiteId =
                websiteRequestResolver.getWebsiteId(httpRequest);

        return categoryService.rejectCategory(
                websiteId,
                categoryId,
                request,
                authentication
        );
    }

    // DEACTIVATE
    @PatchMapping("/{categoryId}/deactivate")
    public CategoryResponseDto deactivateCategory(
            @PathVariable Long categoryId,
            HttpServletRequest httpRequest,
            Authentication authentication
    ) {

        Long websiteId =
                websiteRequestResolver.getWebsiteId(httpRequest);

        return categoryService.deactivateCategory(
                websiteId,
                categoryId,
                authentication
        );
    }

    // PUBLIC APPROVED CATEGORIES
    @GetMapping("/public")
    public List<CategoryPublicResponseDto> getPublicCategories(
            HttpServletRequest httpRequest
    ) {

        Long websiteId =
                websiteRequestResolver.getWebsiteId(httpRequest);

        return categoryService.getPublicCategories(websiteId);
    }

    // PUBLIC CATEGORY BY SLUG
    @GetMapping("/public/{slug}")
    public CategoryPublicResponseDto getPublicCategory(
            @PathVariable String slug,
            HttpServletRequest httpRequest
    ) {

        Long websiteId =
                websiteRequestResolver.getWebsiteId(httpRequest);

        return categoryService.getPublicCategory(
                websiteId,
                slug
        );
    }
}
