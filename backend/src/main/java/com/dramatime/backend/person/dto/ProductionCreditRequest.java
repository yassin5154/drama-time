package com.dramatime.backend.person.dto;

import com.dramatime.backend.person.CreditType;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.UUID;

import jakarta.validation.constraints.PositiveOrZero;

public record ProductionCreditRequest(

        @NotNull
        UUID productionId,

        @NotNull
        CreditType creditType,

        @Size(max = 255)
        String characterName,

        @PositiveOrZero
        Integer displayOrder

) {
}