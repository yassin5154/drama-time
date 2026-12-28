package com.dramatime.backend.person.dto;

import com.dramatime.backend.person.CreditType;

import java.util.UUID;

public record ProductionCreditResponse(
        UUID id,
        UUID productionId,
        String productionTitle,
        CreditType creditType,
        String characterName,
        Integer displayOrder
) {
}