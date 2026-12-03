package main.java.com.platform.ecom.product.controller;

import lombok.RequiredArgsConstructor;
import main.java.com.platform.ecom.product.dto.ProductFilterPublicResponseDto;
import main.java.com.platform.ecom.product.service.ProductFilterPublicService;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/public/stores/{storeKey}/products")
@RequiredArgsConstructor
public class ProductFilterPublicController {

    private final ProductFilterPublicService productFilterPublicService;

    @GetMapping("/filter")
    public List<ProductFilterPublicResponseDto> filterProducts(

            @PathVariable String storeKey,

            @RequestParam(required = false)
            String category,

            @RequestParam(required = false)
            String search,

            @RequestParam(required = false)
            BigDecimal minPrice,

            @RequestParam(required = false)
            BigDecimal maxPrice,

            @RequestParam(required = false)
            Boolean featured

    ) {

        return productFilterPublicService.filterProducts(
                storeKey,
                category,
                search,
                minPrice,
                maxPrice,
                featured
        );
    }
}
