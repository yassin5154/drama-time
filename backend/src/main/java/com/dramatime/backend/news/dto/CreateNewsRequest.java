
package com.dramatime.backend.news.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.util.UUID;

public record CreateNewsRequest(

        @NotBlank
        @Pattern(regexp = "ar|fr|en")
        String originalLanguage,

        UUID authorId,

        String featuredImageUrl

) {
}