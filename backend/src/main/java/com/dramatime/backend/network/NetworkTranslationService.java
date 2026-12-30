package com.dramatime.backend.network;

import com.dramatime.backend.network.dto.NetworkTranslationRequest;
import com.dramatime.backend.network.dto.NetworkTranslationResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class NetworkTranslationService {

    private final NetworkRepository networkRepository;
    private final NetworkTranslationRepository translationRepository;

    public NetworkTranslationService(
            NetworkRepository networkRepository,
            NetworkTranslationRepository translationRepository
    ) {
        this.networkRepository = networkRepository;
        this.translationRepository = translationRepository;
    }

    @Transactional(readOnly = true)
    public List<NetworkTranslationResponse> getTranslations(UUID networkId) {
        findActiveNetwork(networkId);

        return translationRepository.findByNetworkId(networkId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public NetworkTranslationResponse getTranslation(
            UUID networkId,
            String languageCode
    ) {
        findActiveNetwork(networkId);

        NetworkTranslation translation = translationRepository
                .findByNetworkIdAndLanguageCode(
                        networkId,
                        normalizeLanguageCode(languageCode)
                )
                .orElseThrow(() -> new NetworkTranslationNotFoundException(
                        "Network translation not found"
                ));

        return toResponse(translation);
    }

    public NetworkTranslationResponse saveTranslation(
            UUID networkId,
            NetworkTranslationRequest request
    ) {
        Network network = findActiveNetwork(networkId);

        String languageCode = normalizeLanguageCode(request.languageCode());

        NetworkTranslation translation = translationRepository
                .findByNetworkIdAndLanguageCode(networkId, languageCode)
                .orElseGet(NetworkTranslation::new);

        translation.setNetwork(network);
        translation.setLanguageCode(languageCode);
        translation.setName(request.name().trim());
        translation.setDescription(request.description());

        NetworkTranslation savedTranslation =
                translationRepository.saveAndFlush(translation);

        return toResponse(savedTranslation);
    }

    public void deleteTranslation(UUID networkId, String languageCode) {
        findActiveNetwork(networkId);

        NetworkTranslation translation = translationRepository
                .findByNetworkIdAndLanguageCode(
                        networkId,
                        normalizeLanguageCode(languageCode)
                )
                .orElseThrow(() -> new NetworkTranslationNotFoundException(
                        "Network translation not found"
                ));

        translationRepository.delete(translation);
    }

    private Network findActiveNetwork(UUID networkId) {
        return networkRepository.findByIdAndActiveTrue(networkId)
                .orElseThrow(() -> new NetworkNotFoundException(
                        "Network not found"
                ));
    }

    private String normalizeLanguageCode(String languageCode) {
        return languageCode.trim().toLowerCase();
    }

    private NetworkTranslationResponse toResponse(
            NetworkTranslation translation
    ) {
        return new NetworkTranslationResponse(
                translation.getId(),
                translation.getNetwork().getId(),
                translation.getLanguageCode(),
                translation.getName(),
                translation.getDescription(),
                translation.getCreatedAt(),
                translation.getUpdatedAt()
        );
    }
}