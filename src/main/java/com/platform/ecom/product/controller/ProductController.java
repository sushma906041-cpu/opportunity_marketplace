package main.java.com.platform.ecom.product.controller;


import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import main.java.com.platform.ecom.product.dto.ProductRequestDto;
import main.java.com.platform.ecom.product.dto.ProductResponseDto;
import main.java.com.platform.ecom.product.dto.ProductUpdateDto;
import main.java.com.platform.ecom.product.service.ProductService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/store-admin/products")
@PreAuthorize("hasAuthority('ROLE_STORE_ADMIN')")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    // Create product
    @PostMapping
    public ResponseEntity<ProductResponseDto> createProduct(
            @Valid @RequestBody ProductRequestDto request,
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        ProductResponseDto response =
                productService.createProduct(request, userDetails);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // Get all products belonging to current store
    @GetMapping
    public ResponseEntity<List<ProductResponseDto>> getAllProducts(
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        return ResponseEntity.ok(
                productService.getAllProducts(userDetails)
        );
    }

    // Get product by ID
    @GetMapping("/{id}")
    public ResponseEntity<ProductResponseDto> getProductById(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        return ResponseEntity.ok(
                productService.getProductById(id, userDetails)
        );
    }

    // Update product
    @PutMapping("/{id}")
    public ResponseEntity<ProductResponseDto> updateProduct(
            @PathVariable Long id,
            @Valid @RequestBody ProductUpdateDto request,
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        return ResponseEntity.ok(
                productService.updateProduct(id, request, userDetails)
        );
    }

    // Delete product
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProduct(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        productService.deleteProduct(id, userDetails);

        return ResponseEntity.noContent().build();
    }
}