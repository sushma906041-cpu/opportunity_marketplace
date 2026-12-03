package main.java.com.platform.ecom.cart.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record CartItemUpdateDto (
        @NotNull
         @Min(1)
       Integer quantity

) {}

