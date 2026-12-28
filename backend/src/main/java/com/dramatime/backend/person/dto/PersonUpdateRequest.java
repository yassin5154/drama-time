package com.dramatime.backend.person.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record PersonUpdateRequest(

        @NotBlank
        @Size(max = 255)
        String originalName,

        LocalDate birthDate,

        @Pattern(regexp = "^[A-Za-z]{2}$")
        String nationalityCode,

        String profileUrl,

        boolean active

) {
}