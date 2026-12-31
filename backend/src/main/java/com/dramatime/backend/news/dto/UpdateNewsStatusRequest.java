
package com.dramatime.backend.news.dto;

import com.dramatime.backend.news.NewsStatus;
import jakarta.validation.constraints.NotNull;

public record UpdateNewsStatusRequest(

        @NotNull
        NewsStatus status

) {
}
