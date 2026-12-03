package main.java.com.platform.ecom.review.mapper;

import main.java.com.platform.ecom.review.dto.ReviewResponseDto;
import main.java.com.platform.ecom.review.entity.ProductReview;
import org.springframework.stereotype.Component;

@Component
public class ReviewMapper {

    public ReviewResponseDto toDto(ProductReview review) {

        return new ReviewResponseDto(
                review.getId(),
                review.getProduct().getId(),
                review.getProduct().getName(),
                review.getCustomer().getName(),
                review.getRating(),
                review.getTitle(),
                review.getComment(),
                review.getStatus(),
                review.isVerifiedPurchase(),
                review.getCreatedAt(),
                review.getUpdatedAt()
        );
    }
}
