
package com.dramatime.backend.news.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UpdateNewsTranslationRequest(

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
