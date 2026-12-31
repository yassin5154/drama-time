
package com.dramatime.backend.news.dto;

import jakarta.validation.constraints.Pattern;

public record UpdateNewsRequest(

        @Pattern(regexp = "ar|fr|en")
        String originalLanguage,

        String featuredImageUrl

) {
}
