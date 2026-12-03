package main.java.com.platform.ecom.store.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record StoreCreateRequestDto (

        @NotBlank
        @Size(max = 150)
        String name,

        @NotBlank
        @Size(max = 100)
        String slug,

        @Size(max = 255)
        String domain,

        @NotBlank
        String ownerEmail

) {}
