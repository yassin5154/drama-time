package com.dramatime.backend.rating.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record UpdateRatingRequest(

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