package com.platform.ecom.category.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import com.platform.ecom.category.dto.CategoryRequestDto;
import com.platform.ecom.category.dto.CategoryResponseDto;
import com.platform.ecom.category.service.SellerCategoryService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/seller/categories")
@RequiredArgsConstructor
@PreAuthorize("hasAuthority('ROLE_SELLER')")
public class SellerCategoryController {

    private final SellerCategoryService sellerCategoryService;

    /**
     * Seller submits a new category for admin approval.
     */
    @PostMapping
    public ResponseEntity<CategoryResponseDto> createCategory(
            @Valid @RequestBody CategoryRequestDto request,
            @AuthenticationPrincipal UserDetails userDetails
    ) {

        CategoryResponseDto response =
                sellerCategoryService.createCategory(request, userDetails);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    /**
     * Seller views their own category submissions.
     */
    @GetMapping
    public ResponseEntity<List<CategoryResponseDto>> getMyCategories(
            @AuthenticationPrincipal UserDetails userDetails
    ) {

        return ResponseEntity.ok(
                sellerCategoryService.getMyCategories(userDetails)
        );
    }

    /**
     * Seller views one of their own category submissions.
     */
    @GetMapping("/{id}")
    public ResponseEntity<CategoryResponseDto> getMyCategory(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails
    ) {

        return ResponseEntity.ok(
                sellerCategoryService.getMyCategory(id, userDetails)
        );
    }
}
