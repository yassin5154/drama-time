package com.dramatime.backend.network;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface NetworkTranslationRepository
        extends JpaRepository<NetworkTranslation, UUID> {

    List<NetworkTranslation> findByNetworkId(UUID networkId);

    Optional<NetworkTranslation> findByNetworkIdAndLanguageCode(
            UUID networkId,
            String languageCode
    );

    boolean existsByNetworkIdAndLanguageCode(
            UUID networkId,
            String languageCode
    );
}