package com.dramatime.backend.review.dto;

import com.dramatime.backend.review.ReviewStatus;

import java.math.BigDecimal;

public record ReviewRequest(
        BigDecimal score,
        String title,
        String content,
        ReviewStatus status
) {}