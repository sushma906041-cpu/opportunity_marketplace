package main.java.com.platform.ecom.review.dto;

import jakarta.validation.constraints.NotNull;
import main.java.com.platform.ecom.review.entity.ReviewStatus;

public record ReviewModerationRequestDto(
        @NotNull ReviewStatus status ,

        String moderationNote
) {
}
