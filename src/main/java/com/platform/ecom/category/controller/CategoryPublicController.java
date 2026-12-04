package com.platform.ecom.category.controller;

import lombok.RequiredArgsConstructor;
import com.platform.ecom.category.dto.CategoryPublicResponseDto;
import com.platform.ecom.category.service.CategoryPublicService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;



@RestController
@RequestMapping("/api/public/categories")
@RequiredArgsConstructor
public class CategoryPublicController {

    private final CategoryPublicService categoryPublicService;

    // GET ALL APPROVED CATEGORIES
    @GetMapping
    public ResponseEntity<List<CategoryPublicResponseDto>> getCategories() {

        return ResponseEntity.ok(
                categoryPublicService.getCategories()
        );
    }

    // GET APPROVED CATEGORY BY SLUG
    @GetMapping("/{categorySlug}")
    public ResponseEntity<CategoryPublicResponseDto> getCategory(
            @PathVariable String categorySlug
    ) {

        return ResponseEntity.ok(
                categoryPublicService.getCategory(categorySlug)
        );
    }
}