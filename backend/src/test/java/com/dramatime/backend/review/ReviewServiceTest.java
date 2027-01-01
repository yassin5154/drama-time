package com.dramatime.backend.review;

import com.dramatime.backend.production.Production;
import com.dramatime.backend.production.ProductionRepository;
import com.dramatime.backend.review.dto.ReviewResponse;
import com.dramatime.backend.user.User;
import com.dramatime.backend.user.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReviewServiceTest {

    @Mock
    private ReviewRepository reviewRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private ProductionRepository productionRepository;

    @Mock
    private ReviewMapper reviewMapper;

    @InjectMocks
    private ReviewService reviewService;

    // Tests will go here.

    @Test
    void getProductionReviewsShouldReturnPublishedReviews() {
        UUID productionId = UUID.randomUUID();

        Review review = mock(Review.class);
        ReviewResponse response = mock(ReviewResponse.class);

        when(reviewRepository.findByProduction_IdAndStatusOrderByCreatedAtDesc(
                productionId, ReviewStatus.PUBLISHED
        )).thenReturn(List.of(review));

        when(reviewMapper.toResponse(review)).thenReturn(response);

        List<ReviewResponse> result =
                reviewService.getProductionReviews(productionId);

        assertEquals(1, result.size());
        assertSame(response, result.get(0));

        verify(reviewRepository)
                .findByProduction_IdAndStatusOrderByCreatedAtDesc(
                        productionId, ReviewStatus.PUBLISHED
                );
    }

    @Test
    void getUserReviewsShouldReturnUserReviews() {
        UUID userId = UUID.randomUUID();

        Review review = mock(Review.class);
        ReviewResponse response = mock(ReviewResponse.class);

        when(reviewRepository.findByUser_IdOrderByUpdatedAtDesc(userId))
                .thenReturn(List.of(review));

        when(reviewMapper.toResponse(review)).thenReturn(response);

        List<ReviewResponse> result = reviewService.getUserReviews(userId);

        assertEquals(1, result.size());
        assertSame(response, result.get(0));

        verify(reviewRepository).findByUser_IdOrderByUpdatedAtDesc(userId);
    }

    @Test
    void getUserReviewShouldReturnReviewWhenFound() {
        UUID userId = UUID.randomUUID();
        UUID productionId = UUID.randomUUID();

        Review review = mock(Review.class);
        ReviewResponse response = mock(ReviewResponse.class);

        when(reviewRepository.findByUser_IdAndProduction_Id(
                userId, productionId
        )).thenReturn(Optional.of(review));

        when(reviewMapper.toResponse(review)).thenReturn(response);

        ReviewResponse result =
                reviewService.getUserReview(userId, productionId);

        assertSame(response, result);

        verify(reviewRepository)
                .findByUser_IdAndProduction_Id(userId, productionId);
    }

    @Test
    void getUserReviewShouldThrowExceptionWhenReviewDoesNotExist() {
        UUID userId = UUID.randomUUID();
        UUID productionId = UUID.randomUUID();

        when(reviewRepository.findByUser_IdAndProduction_Id(
                userId, productionId
        )).thenReturn(Optional.empty());

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> reviewService.getUserReview(userId, productionId)
        );

        assertEquals("Review not found", exception.getMessage());
    }

    @Test
    void createReviewShouldCreateReviewSuccessfully() {
        UUID userId = UUID.randomUUID();
        UUID productionId = UUID.randomUUID();

        BigDecimal score = new BigDecimal("8.5");

        User user = mock(User.class);
        Production production = mock(Production.class);
        Review savedReview = mock(Review.class);
        ReviewResponse response = mock(ReviewResponse.class);

        when(reviewRepository.existsByUser_IdAndProduction_Id(
                userId, productionId
        )).thenReturn(false);

        when(userRepository.findById(userId))
                .thenReturn(Optional.of(user));

        when(productionRepository.findById(productionId))
                .thenReturn(Optional.of(production));

        when(reviewRepository.save(any(Review.class)))
                .thenReturn(savedReview);

        when(reviewMapper.toResponse(savedReview))
                .thenReturn(response);

        ReviewResponse result = reviewService.createReview(
                userId,
                productionId,
                score,
                "Amazing drama",
                "A very interesting story.",
                ReviewStatus.PUBLISHED
        );

        assertSame(response, result);

        verify(reviewRepository).save(argThat(review ->
                review.getUser() == user
                        && review.getProduction() == production
                        && review.getScore().equals(score)
                        && review.getTitle().equals("Amazing drama")
                        && review.getContent().equals("A very interesting story.")
                        && review.getStatus() == ReviewStatus.PUBLISHED
        ));
    }

    @Test
    void createReviewShouldThrowExceptionWhenReviewAlreadyExists() {
        UUID userId = UUID.randomUUID();
        UUID productionId = UUID.randomUUID();

        when(reviewRepository.existsByUser_IdAndProduction_Id(
                userId, productionId
        )).thenReturn(true);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> reviewService.createReview(
                        userId,
                        productionId,
                        new BigDecimal("8.5"),
                        "Amazing drama",
                        "Great story.",
                        ReviewStatus.PUBLISHED
                )
        );

        assertEquals(
                "User has already reviewed this production",
                exception.getMessage()
        );

        verify(userRepository, never()).findById(any());
        verify(productionRepository, never()).findById(any());
        verify(reviewRepository, never()).save(any());
    }

    @Test
    void createReviewShouldThrowExceptionWhenScoreIsBelowZero() {
        UUID userId = UUID.randomUUID();
        UUID productionId = UUID.randomUUID();

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> reviewService.createReview(
                        userId,
                        productionId,
                        new BigDecimal("-0.1"),
                        "Test",
                        "Test content",
                        ReviewStatus.PUBLISHED
                )
        );

        assertEquals(
                "Score must be between 0 and 10 with at most one decimal place",
                exception.getMessage()
        );

        verifyNoInteractions(reviewRepository, userRepository, productionRepository);
    }

    @Test
    void createReviewShouldThrowExceptionWhenScoreIsAboveTen() {
        UUID userId = UUID.randomUUID();
        UUID productionId = UUID.randomUUID();

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> reviewService.createReview(
                        userId,
                        productionId,
                        new BigDecimal("10.1"),
                        "Test",
                        "Test content",
                        ReviewStatus.PUBLISHED
                )
        );

        assertEquals(
                "Score must be between 0 and 10 with at most one decimal place",
                exception.getMessage()
        );

        verifyNoInteractions(
                reviewRepository,
                userRepository,
                productionRepository
        );
    }

    @Test
    void createReviewShouldThrowExceptionWhenScoreHasMoreThanOneDecimalPlace() {
        UUID userId = UUID.randomUUID();
        UUID productionId = UUID.randomUUID();

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> reviewService.createReview(
                        userId,
                        productionId,
                        new BigDecimal("8.55"),
                        "Test",
                        "Test content",
                        ReviewStatus.PUBLISHED
                )
        );

        assertEquals(
                "Score must be between 0 and 10 with at most one decimal place",
                exception.getMessage()
        );

        verifyNoInteractions(
                reviewRepository,
                userRepository,
                productionRepository
        );
    }

    @Test
    void createReviewShouldThrowExceptionWhenScoreIsNull() {
        UUID userId = UUID.randomUUID();
        UUID productionId = UUID.randomUUID();

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> reviewService.createReview(
                        userId,
                        productionId,
                        null,
                        "Test",
                        "Test content",
                        ReviewStatus.PUBLISHED
                )
        );

        assertEquals(
                "Score must be between 0 and 10 with at most one decimal place",
                exception.getMessage()
        );

        verifyNoInteractions(
                reviewRepository,
                userRepository,
                productionRepository
        );
    }

    @Test
    void createReviewShouldThrowExceptionWhenStatusIsNull() {
        UUID userId = UUID.randomUUID();
        UUID productionId = UUID.randomUUID();

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> reviewService.createReview(
                        userId,
                        productionId,
                        new BigDecimal("8.5"),
                        "Test",
                        "Test content",
                        null
                )
        );

        assertEquals("Review status is required", exception.getMessage());

        verifyNoInteractions(
                reviewRepository,
                userRepository,
                productionRepository
        );
    }

    @Test
    void createReviewShouldThrowExceptionWhenUserDoesNotExist() {
        UUID userId = UUID.randomUUID();
        UUID productionId = UUID.randomUUID();

        when(reviewRepository.existsByUser_IdAndProduction_Id(
                userId, productionId
        )).thenReturn(false);

        when(userRepository.findById(userId))
                .thenReturn(Optional.empty());

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> reviewService.createReview(
                        userId,
                        productionId,
                        new BigDecimal("8.5"),
                        "Test",
                        "Test content",
                        ReviewStatus.PUBLISHED
                )
        );

        assertEquals("User not found", exception.getMessage());

        verify(productionRepository, never()).findById(any());
        verify(reviewRepository, never()).save(any());
    }

    @Test
    void createReviewShouldThrowExceptionWhenProductionDoesNotExist() {
        UUID userId = UUID.randomUUID();
        UUID productionId = UUID.randomUUID();

        User user = mock(User.class);

        when(reviewRepository.existsByUser_IdAndProduction_Id(
                userId, productionId
        )).thenReturn(false);

        when(userRepository.findById(userId))
                .thenReturn(Optional.of(user));

        when(productionRepository.findById(productionId))
                .thenReturn(Optional.empty());

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> reviewService.createReview(
                        userId,
                        productionId,
                        new BigDecimal("8.5"),
                        "Test",
                        "Test content",
                        ReviewStatus.PUBLISHED
                )
        );

        assertEquals("Production not found", exception.getMessage());

        verify(reviewRepository, never()).save(any());
    }

    @Test
    void updateReviewShouldUpdateExistingReviewSuccessfully() {
        UUID userId = UUID.randomUUID();
        UUID reviewId = UUID.randomUUID();

        Review review = mock(Review.class);
        ReviewResponse response = mock(ReviewResponse.class);

        when(reviewRepository.findByIdAndUser_Id(reviewId, userId))
                .thenReturn(Optional.of(review));

        when(reviewRepository.save(review)).thenReturn(review);
        when(reviewMapper.toResponse(review)).thenReturn(response);

        ReviewResponse result = reviewService.updateReview(
                userId,
                reviewId,
                new BigDecimal("9.0"),
                "Updated title",
                "Updated content",
                ReviewStatus.PUBLISHED
        );

        assertSame(response, result);

        verify(review).setScore(new BigDecimal("9.0"));
        verify(review).setTitle("Updated title");
        verify(review).setContent("Updated content");
        verify(review).setStatus(ReviewStatus.PUBLISHED);
        verify(reviewRepository).save(review);
    }

    @Test
    void updateReviewShouldThrowExceptionWhenReviewDoesNotExist() {
        UUID userId = UUID.randomUUID();
        UUID reviewId = UUID.randomUUID();

        when(reviewRepository.findByIdAndUser_Id(reviewId, userId))
                .thenReturn(Optional.empty());

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> reviewService.updateReview(
                        userId,
                        reviewId,
                        new BigDecimal("9.0"),
                        "Updated title",
                        "Updated content",
                        ReviewStatus.PUBLISHED
                )
        );

        assertEquals("Review not found", exception.getMessage());

        verify(reviewRepository, never()).save(any());
    }

    @Test
    void updateReviewShouldThrowExceptionWhenScoreIsInvalid() {
        UUID userId = UUID.randomUUID();
        UUID reviewId = UUID.randomUUID();

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> reviewService.updateReview(
                        userId,
                        reviewId,
                        new BigDecimal("10.5"),
                        "Updated title",
                        "Updated content",
                        ReviewStatus.PUBLISHED
                )
        );

        assertEquals(
                "Score must be between 0 and 10 with at most one decimal place",
                exception.getMessage()
        );

        verifyNoInteractions(reviewRepository);
    }

    @Test
    void updateReviewShouldThrowExceptionWhenStatusIsNull() {
        UUID userId = UUID.randomUUID();
        UUID reviewId = UUID.randomUUID();

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> reviewService.updateReview(
                        userId,
                        reviewId,
                        new BigDecimal("9.0"),
                        "Updated title",
                        "Updated content",
                        null
                )
        );

        assertEquals("Review status is required", exception.getMessage());

        verifyNoInteractions(reviewRepository);
    }

    @Test
    void deleteReviewShouldDeleteExistingReview() {
        UUID userId = UUID.randomUUID();
        UUID reviewId = UUID.randomUUID();

        Review review = mock(Review.class);

        when(reviewRepository.findByIdAndUser_Id(reviewId, userId))
                .thenReturn(Optional.of(review));

        assertDoesNotThrow(
                () -> reviewService.deleteReview(userId, reviewId)
        );

        verify(reviewRepository).delete(review);
    }

    @Test
    void deleteReviewShouldThrowExceptionWhenReviewDoesNotExist() {
        UUID userId = UUID.randomUUID();
        UUID reviewId = UUID.randomUUID();

        when(reviewRepository.findByIdAndUser_Id(reviewId, userId))
                .thenReturn(Optional.empty());

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> reviewService.deleteReview(userId, reviewId)
        );

        assertEquals("Review not found", exception.getMessage());

        verify(reviewRepository, never()).delete(any());
    }

    @Test
    void getUserIdByUsernameShouldReturnUserIdWhenUserExists() {
        UUID userId = UUID.randomUUID();
        String username = "testuser";

        User user = mock(User.class);

        when(userRepository.findByUsername(username))
                .thenReturn(Optional.of(user));

        when(user.getId()).thenReturn(userId);

        UUID result = reviewService.getUserIdByUsername(username);

        assertEquals(userId, result);

        verify(userRepository).findByUsername(username);
    }

    @Test
    void getUserIdByUsernameShouldThrowExceptionWhenUserDoesNotExist() {
        String username = "unknownuser";

        when(userRepository.findByUsername(username))
                .thenReturn(Optional.empty());

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> reviewService.getUserIdByUsername(username)
        );

        assertEquals("User not found", exception.getMessage());

        verify(userRepository).findByUsername(username);
    }
}