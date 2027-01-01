package com.dramatime.backend.review;

import com.dramatime.backend.production.Production;
import com.dramatime.backend.production.ProductionRepository;
import com.dramatime.backend.review.dto.ReviewResponse;
import com.dramatime.backend.user.User;
import com.dramatime.backend.user.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Service
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final UserRepository userRepository;
    private final ProductionRepository productionRepository;
    private final ReviewMapper reviewMapper;

    public ReviewService(
            ReviewRepository reviewRepository,
            UserRepository userRepository,
            ProductionRepository productionRepository,
            ReviewMapper reviewMapper
    ) {
        this.reviewRepository = reviewRepository;
        this.userRepository = userRepository;
        this.productionRepository = productionRepository;
        this.reviewMapper = reviewMapper;
    }

    @Transactional(readOnly = true)
    public List<ReviewResponse> getProductionReviews(UUID productionId) {
        return reviewRepository
                .findByProduction_IdAndStatusOrderByCreatedAtDesc(
                        productionId,
                        ReviewStatus.PUBLISHED
                )
                .stream()
                .map(reviewMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ReviewResponse> getUserReviews(UUID userId) {
        return reviewRepository
                .findByUser_IdOrderByUpdatedAtDesc(userId)
                .stream()
                .map(reviewMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public ReviewResponse getUserReview(UUID userId, UUID productionId) {
        Review review = reviewRepository
                .findByUser_IdAndProduction_Id(userId, productionId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Review not found")
                );

        return reviewMapper.toResponse(review);
    }

    @Transactional
    public ReviewResponse createReview(
            UUID userId,
            UUID productionId,
            BigDecimal score,
            String title,
            String content,
            ReviewStatus status
    ) {
        validateScore(score);

        if (status == null) {
            throw new IllegalArgumentException("Review status is required");
        }

        if (reviewRepository.existsByUser_IdAndProduction_Id(
                userId, productionId
        )) {
            throw new IllegalArgumentException(
                    "User has already reviewed this production"
            );
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new IllegalArgumentException("User not found")
                );

        Production production = productionRepository.findById(productionId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Production not found")
                );

        Review review = new Review();
        review.setUser(user);
        review.setProduction(production);
        review.setScore(score);
        review.setTitle(title);
        review.setContent(content);
        review.setStatus(status);

        Review savedReview = reviewRepository.save(review);

        return reviewMapper.toResponse(savedReview);
    }

    @Transactional
    public ReviewResponse updateReview(
            UUID userId,
            UUID reviewId,
            BigDecimal score,
            String title,
            String content,
            ReviewStatus status
    ) {
        validateScore(score);

        if (status == null) {
            throw new IllegalArgumentException("Review status is required");
        }

        Review review = reviewRepository
                .findByIdAndUser_Id(reviewId, userId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Review not found")
                );

        review.setScore(score);
        review.setTitle(title);
        review.setContent(content);
        review.setStatus(status);

        Review updatedReview = reviewRepository.save(review);

        return reviewMapper.toResponse(updatedReview);
    }

    @Transactional
    public void deleteReview(UUID userId, UUID reviewId) {
        Review review = reviewRepository
                .findByIdAndUser_Id(reviewId, userId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Review not found")
                );

        reviewRepository.delete(review);
    }

    @Transactional(readOnly = true)
    public UUID getUserIdByUsername(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() ->
                        new IllegalArgumentException("User not found")
                )
                .getId();
    }

    private void validateScore(BigDecimal score) {
        if (score == null
                || score.compareTo(BigDecimal.ZERO) < 0
                || score.compareTo(BigDecimal.TEN) > 0
                || score.scale() > 1) {
            throw new IllegalArgumentException(
                    "Score must be between 0 and 10 with at most one decimal place"
            );
        }
    }
}