package com.platform.ecom.category.controller;

import com.platform.ecom.category.dto.admin.CategoryRejectionRequestDto;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import com.platform.ecom.category.dto.CategoryResponseDto;
import com.platform.ecom.category.service.AdminCategoryService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/categories")
@RequiredArgsConstructor
@PreAuthorize("hasAuthority('ROLE_ADMIN')")
public class AdminCategoryController {

    private final AdminCategoryService adminCategoryService;

    // Admin views pending category submissions
    @GetMapping("/pending")
    public ResponseEntity<List<CategoryResponseDto>> getPendingCategories() {

        return ResponseEntity.ok(
                adminCategoryService.getPendingCategories()
        );
    }

    // Admin views a category submission
    @GetMapping("/{id}")
    public ResponseEntity<CategoryResponseDto> getCategoryById(
            @PathVariable Long id
    ) {

        return ResponseEntity.ok(
                adminCategoryService.getCategoryById(id)
        );
    }

    // Admin approves a pending category
    @PatchMapping("/{id}/approve")
    public ResponseEntity<CategoryResponseDto> approveCategory(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails
    ) {

        return ResponseEntity.ok(
                adminCategoryService.approveCategory(id, userDetails)
        );
    }

    // Admin rejects a pending category
    @PatchMapping("/{id}/reject")
    public ResponseEntity<CategoryResponseDto> rejectCategory(
            @PathVariable Long id,
            @Valid @RequestBody CategoryRejectionRequestDto request,
            @AuthenticationPrincipal UserDetails userDetails
    ) {

        return ResponseEntity.ok(
                adminCategoryService.rejectCategory(
                        id,
                        request.rejectionReason(),
                        userDetails
                )
        );
    }

    // Admin deactivates an approved category
    @PatchMapping("/{id}/deactivate")
    public ResponseEntity<CategoryResponseDto> deactivateCategory(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails
    ) {

        return ResponseEntity.ok(
                adminCategoryService.deactivateCategory(id, userDetails)
        );
    }
}
