
package com.dramatime.backend.news.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CreateNewsTranslationRequest(

        @NotBlank
        @Pattern(regexp = "ar|fr|en")
        String languageCode,

        @NotBlank
        @Size(max = 255)
        String title,

        @NotBlank
        @Size(max = 300)
        String slug,

        String excerpt,

        @NotBlank
        String content

) {
}
