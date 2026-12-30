package com.dramatime.backend.network.dto;

import com.dramatime.backend.network.NetworkRelationshipType;
import jakarta.validation.constraints.NotNull;

public record NetworkRelationshipRequest(

        @NotNull
        NetworkRelationshipType relationshipType

) {
}