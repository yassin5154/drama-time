package com.dramatime.backend.review;

import com.dramatime.backend.review.dto.ReviewResponse;
import org.springframework.stereotype.Component;

@Component
public class ReviewMapper {

    public ReviewResponse toResponse(Review review) {
        return new ReviewResponse(
                review.getId(),
                review.getProduction().getId(),
                review.getProduction().getOriginalTitle(),
                review.getScore(),
                review.getTitle(),
                review.getContent(),
                review.getStatus(),
                review.getCreatedAt(),
                review.getUpdatedAt()
        );
    }
}