package main.java.com.platform.ecom.product.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.util.List;

public record ProductUpdateDto (
        @NotBlank
        @Size(max = 150)
        String name,

        @NotBlank
        @Size(max = 80)
        String sku,

        @Size(max = 2000)
        String description,

        @NotNull
        @DecimalMin(value = "0.01")
        @Digits(integer = 10, fraction = 2)
        BigDecimal price,

        @DecimalMin(value = "0.00")
        @Digits(integer = 10, fraction = 2)
        BigDecimal compareAtPrice,

        @NotNull
        @NotEmpty
        @Size(max = 10)
        List<@NotBlank @Size(max = 1000) String> imageUrls,

        @NotNull
        Long categoryId,

        Boolean active,

        Boolean featured

){
}
