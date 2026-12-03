package main.java.com.platform.ecom.category.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import main.java.com.platform.ecom.category.dto.CategoryRequestDto;
import main.java.com.platform.ecom.category.dto.CategoryResponseDto;
import main.java.com.platform.ecom.category.dto.CategoryUpdateDto;
import main.java.com.platform.ecom.category.service.CategoryService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/store-admin/categories")
@PreAuthorize("hasAuthority('ROLE_STORE_ADMIN')")
public class CategoryController {

    private final CategoryService categoryService;

    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    // Create category
    @PostMapping
    public ResponseEntity<CategoryResponseDto> createCategory(
            @Valid @RequestBody CategoryRequestDto request,
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        CategoryResponseDto response =
                categoryService.createCategory(request, userDetails);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // Get all categories belonging to current store
    @GetMapping
    public ResponseEntity<List<CategoryResponseDto>> getAllCategories(
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        return ResponseEntity.ok(
                categoryService.getAllCategories(userDetails)
        );
    }

    // Get category by ID
    @GetMapping("/{id}")
    public ResponseEntity<CategoryResponseDto> getCategoryById(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        return ResponseEntity.ok(
                categoryService.getCategoryById(id, userDetails)
        );
    }

    // Update category
    @PutMapping("/{id}")
    public ResponseEntity<CategoryResponseDto> updateCategory(
            @PathVariable Long id,
            @Valid @RequestBody CategoryUpdateDto request,
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        return ResponseEntity.ok(
                categoryService.updateCategory(id, request, userDetails)
        );
    }

    // Delete category
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCategory(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        categoryService.deleteCategory(id, userDetails);

        return ResponseEntity.noContent().build();
    }
}
