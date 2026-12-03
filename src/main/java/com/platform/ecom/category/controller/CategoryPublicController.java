package main.java.com.platform.ecom.category.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import main.java.com.platform.ecom.category.dto.CategoryPublicResponseDto;
import main.java.com.platform.ecom.category.dto.CategoryRequestDto;
import main.java.com.platform.ecom.category.dto.CategoryResponseDto;
import main.java.com.platform.ecom.category.service.CategoryPublicService;
import main.java.com.platform.ecom.category.service.CategoryService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/public/stores/{storeKey}/categories")
@RequiredArgsConstructor
public class CategoryPublicController {

    private final CategoryPublicService categoryPublicService;

    // GET all categories
    @GetMapping
    public List<CategoryPublicResponseDto> getCategories(
            @PathVariable String storeKey
    ) {
        return categoryPublicService.getCategories(storeKey);
    }

    // GET category by slug
    @GetMapping("/{categorySlug}")
    public CategoryPublicResponseDto getCategory(
            @PathVariable String storeKey,
            @PathVariable String categorySlug
    ) {
        return categoryPublicService.getCategory(
                storeKey,
                categorySlug
        );
    }

}
