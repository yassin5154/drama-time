
package com.dramatime.backend.media.dto;

import com.dramatime.backend.media.MediaType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record CreateMediaAssetRequest(

        @NotBlank
        @Size(max = 255)
        String fileName,

        @NotBlank
        String fileUrl,

        @NotBlank
        @Size(max = 500)
        String storageKey,

        @NotNull
        MediaType mediaType,

        @NotBlank
        @Size(max = 100)
        String mimeType,

        @Positive
        long fileSize

) {
}
