package com.dramatime.backend.rating.dto;

import com.dramatime.backend.rating.RatingCategory;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;

public record CreateRatingRequest(

        @NotNull
        LocalDate broadcastDate,

        @NotNull
        RatingCategory category,

        @NotNull
        @DecimalMin("0.000")
        @Digits(integer = 3, fraction = 3)
        BigDecimal ratingValue,

        @DecimalMin("0.000")
        @Digits(integer = 3, fraction = 3)
        BigDecimal shareValue,

        @Positive
        Integer weeklyRank,

        @Size(max = 150)
        String source

) {}