package main.java.com.platform.ecom.store.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record StoreUpdateRequestDto(
        @NotBlank(message = "Store name is required")
        @Size(max = 150)
        String name,

        @NotBlank(message = "Store slug is required")
        @Size(max = 100)
        String slug,

        @Size(max = 255)
        String domain

) {
}
