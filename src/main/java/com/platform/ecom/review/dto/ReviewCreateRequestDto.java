package main.java.com.platform.ecom.review.dto;

import jakarta.validation.constraints.*;

public record ReviewCreateRequestDto (

        @NotNull
        @Min(1)
        @Max(5)
        Integer rating,

        @Size(max = 150)
        String title,

        @NotBlank
        @Size(max = 2000)
        String comment
)

        {}