package com.dramatime.backend.network.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record NetworkTranslationRequest(

        @NotBlank
        @Pattern(regexp = "ar|fr|en")
        String languageCode,

        @NotBlank
        @Size(max = 150)
        String name,

        String description

) {
}