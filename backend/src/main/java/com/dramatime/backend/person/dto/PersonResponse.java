package com.dramatime.backend.person.dto;

import java.time.LocalDate;
import java.util.UUID;

public record PersonResponse(
        UUID id,
        String originalName,
        LocalDate birthDate,
        String nationalityCode,
        String profileUrl,
        boolean active
) {
}