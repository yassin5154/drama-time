package com.dramatime.backend.rating;

import org.springframework.web.bind.annotation.*;

import com.dramatime.backend.rating.dto.CreateRatingRequest;
import com.dramatime.backend.rating.dto.RatingResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;
import java.util.UUID;

import java.util.List;

import java.time.LocalDate;
import org.springframework.web.bind.annotation.RequestParam;

import com.dramatime.backend.rating.dto.UpdateRatingRequest;

@RestController
@RequestMapping("/api/v1")
public class RatingController {

    private final RatingService ratingService;

    public RatingController(RatingService ratingService) {
        this.ratingService = ratingService;
    }

    @PostMapping("/productions/{productionId}/ratings")
    @ResponseStatus(HttpStatus.CREATED)
    public RatingResponse createRating(
            @PathVariable UUID productionId,
            @Valid @RequestBody CreateRatingRequest request
    ) {
        return ratingService.createRating(productionId, request);
    }

    @GetMapping("/ratings/{ratingId}")
    public RatingResponse getRatingById(
            @PathVariable UUID ratingId
    ) {
        return ratingService.getRatingById(ratingId);
    }

    @GetMapping("/productions/{productionId}/ratings")
    public List<RatingResponse> getRatingsByProduction(
            @PathVariable UUID productionId
    ) {
        return ratingService.getRatingsByProduction(productionId);
    }

    @GetMapping("/productions/{productionId}/ratings/category/{category}")
    public List<RatingResponse> getRatingsByCategory(
            @PathVariable UUID productionId,
            @PathVariable RatingCategory category
    ) {
        return ratingService.getRatingsByCategory(productionId, category);
    }

    @GetMapping("/productions/{productionId}/ratings/date")
    public List<RatingResponse> getRatingsByDate(
            @PathVariable UUID productionId,
            @RequestParam LocalDate broadcastDate
    ) {
        return ratingService.getRatingsByDate(productionId, broadcastDate);
    }

    @GetMapping("/productions/{productionId}/ratings/specific")
    public RatingResponse getRatingByProductionDateAndCategory(
            @PathVariable UUID productionId,
            @RequestParam LocalDate broadcastDate,
            @RequestParam RatingCategory category
    ) {
        return ratingService.getRatingByProductionDateAndCategory(
                productionId,
                broadcastDate,
                category
        );
    }

    @GetMapping("/ratings/leaderboard")
    public List<RatingResponse> getRatingsByBroadcastDate(
            @RequestParam LocalDate broadcastDate
    ) {
        return ratingService.getRatingsByBroadcastDate(broadcastDate);
    }

    @PutMapping("/ratings/{ratingId}")
    public RatingResponse updateRating(
            @PathVariable UUID ratingId,
            @Valid @RequestBody UpdateRatingRequest request
    ) {
        return ratingService.updateRating(ratingId, request);
    }

    @DeleteMapping("/ratings/{ratingId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteRating(
            @PathVariable UUID ratingId
    ) {
        ratingService.deleteRating(ratingId);
    }
}