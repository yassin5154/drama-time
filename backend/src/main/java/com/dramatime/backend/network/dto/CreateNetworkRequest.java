package com.dramatime.backend.network.dto;

import com.dramatime.backend.network.NetworkType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateNetworkRequest(

        @NotBlank
        @Size(max = 150)
        String name,

        @NotBlank
        @Size(max = 100)
        String slug,

        @Size(min = 2, max = 2)
        String countryCode,

        @NotNull
        NetworkType networkType,

        String logoUrl,

        String websiteUrl

) {
}