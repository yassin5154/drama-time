package com.dramatime.backend.review;

import com.dramatime.backend.review.dto.ReviewRequest;
import com.dramatime.backend.review.dto.ReviewResponse;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1")
public class ReviewController {

    private final ReviewService reviewService;

    public ReviewController(ReviewService reviewService) {
        this.reviewService = reviewService;
    }

    @GetMapping("/productions/{productionId}/reviews")
    public List<ReviewResponse> getProductionReviews(
            @PathVariable UUID productionId
    ) {
        return reviewService.getProductionReviews(productionId);
    }

    @GetMapping("/reviews/me")
    public List<ReviewResponse> getMyReviews(
            java.security.Principal principal
    ) {
        UUID userId = reviewService.getUserIdByUsername(principal.getName());
        return reviewService.getUserReviews(userId);
    }

    @GetMapping("/reviews/production/{productionId}/me")
    public ReviewResponse getMyReviewForProduction(
            @PathVariable UUID productionId,
            java.security.Principal principal
    ) {
        UUID userId = reviewService.getUserIdByUsername(principal.getName());
        return reviewService.getUserReview(userId, productionId);
    }

    @PostMapping("/productions/{productionId}/reviews")
    @ResponseStatus(HttpStatus.CREATED)
    public ReviewResponse createReview(
            @PathVariable UUID productionId,
            @RequestBody ReviewRequest request,
            java.security.Principal principal
    ) {
        UUID userId = reviewService.getUserIdByUsername(principal.getName());

        return reviewService.createReview(
                userId,
                productionId,
                request.score(),
                request.title(),
                request.content(),
                request.status()
        );
    }

    @PutMapping("/reviews/{reviewId}")
    public ReviewResponse updateReview(
            @PathVariable UUID reviewId,
            @RequestBody ReviewRequest request,
            java.security.Principal principal
    ) {
        UUID userId = reviewService.getUserIdByUsername(principal.getName());

        return reviewService.updateReview(
                userId,
                reviewId,
                request.score(),
                request.title(),
                request.content(),
                request.status()
        );
    }

    @DeleteMapping("/reviews/{reviewId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteReview(
            @PathVariable UUID reviewId,
            java.security.Principal principal
    ) {
        UUID userId = reviewService.getUserIdByUsername(principal.getName());
        reviewService.deleteReview(userId, reviewId);
    }
}