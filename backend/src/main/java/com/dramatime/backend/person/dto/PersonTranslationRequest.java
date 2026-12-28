package com.dramatime.backend.person.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record PersonTranslationRequest(

        @NotBlank
        @Pattern(regexp = "^(ar|fr|en)$")
        String languageCode,

        @NotBlank
        @Size(max = 255)
        String name,

        String biography

) {
}