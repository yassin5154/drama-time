package com.dramatime.backend.genre.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record GenreTranslationRequest(

        @NotBlank(message = "Language code is required")
        @Pattern(
                regexp = "^(ar|fr|en)$",
                message = "Language code must be ar, fr, or en"
        )
        String languageCode,

        @NotBlank(message = "Translation name is required")
        @Size(max = 100, message = "Translation name must not exceed 100 characters")
        String name

) {
}