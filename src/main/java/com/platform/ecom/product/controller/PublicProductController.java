package main.java.com.platform.ecom.product.controller;

import main.java.com.platform.ecom.product.dto.ProductPublicResponseDto;
import main.java.com.platform.ecom.product.service.ProductPublicService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/public/stores/{storeKey}")
public class PublicProductController {

    private final ProductPublicService productPublicService;

    public PublicProductController(
            ProductPublicService productPublicService
    ) {
        this.productPublicService = productPublicService;
    }


    // GET ALL PRODUCTS OR SEARCH PRODUCTS
    @GetMapping("/products")
    public ResponseEntity<List<ProductPublicResponseDto>> getStoreProducts(
            @PathVariable String storeKey,
            @RequestParam(required = false) String search
    ) {

        return ResponseEntity.ok(
                productPublicService.getStoreProducts(
                        storeKey,
                        search
                )
        );
    }


    // GET PRODUCT DETAILS
    @GetMapping("/products/{slug}")
    public ResponseEntity<ProductPublicResponseDto> getProductBySlug(
            @PathVariable String storeKey,
            @PathVariable String slug
    ) {

        return ResponseEntity.ok(
                productPublicService.getProductBySlug(
                        storeKey,
                        slug
                )
        );
    }


    // GET PRODUCTS BY CATEGORY
    @GetMapping("/categories/{categorySlug}/products")
    public ResponseEntity<List<ProductPublicResponseDto>>
    getProductsByCategory(
            @PathVariable String storeKey,
            @PathVariable String categorySlug
    ) {

        return ResponseEntity.ok(
                productPublicService.getProductsByCategory(
                        storeKey,
                        categorySlug
                )
        );
    }
}
