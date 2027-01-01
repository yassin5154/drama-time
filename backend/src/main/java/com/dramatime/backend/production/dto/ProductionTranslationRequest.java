
package com.dramatime.backend.production.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record ProductionTranslationRequest(

        @NotBlank
        @Pattern(regexp = "ar|fr|en", message = "Language code must be ar, fr, or en")
        String languageCode,

        @NotBlank
        @Size(max = 255)
        String title,

        String description

) {
}
